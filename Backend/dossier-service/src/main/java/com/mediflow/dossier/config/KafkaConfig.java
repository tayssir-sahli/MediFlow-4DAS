package com.mediflow.dossier.config;

import com.mediflow.dossier.exception.EvenementInvalideException;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.RetryListener;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class KafkaConfig {

    /** 3 nouvelles tentatives, une par seconde, puis envoi du message dans consultation.terminee.DLT. */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3L));
        handler.addNotRetryableExceptions(EvenementInvalideException.class);

        // Le message « Seek to current after exception » est interne à Spring : on le masque.
        handler.setLogLevel(KafkaException.Level.DEBUG);

        // À la place, une ligne claire par tentative. On n'écrit jamais le contenu du message (données médicales).
        handler.setRetryListeners(new RetryListener() {
            @Override
            public void failedDelivery(ConsumerRecord<?, ?> record, Exception ex, int deliveryAttempt) {
                Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                log.warn("Échec du traitement du message {}-{}@{} (tentative {}) : {}",
                        record.topic(), record.partition(), record.offset(), deliveryAttempt,
                        cause.getClass().getSimpleName());
            }

            @Override
            public void recovered(ConsumerRecord<?, ?> record, Exception ex) {
                log.error("Message {}-{}@{} envoyé dans le topic des rejets (.DLT) : à examiner",
                        record.topic(), record.partition(), record.offset());
            }
        });
        return handler;
    }

    @Bean
    public NewTopic consultationTermineeDlt() {
        return TopicBuilder.name("consultation.terminee.DLT").partitions(1).replicas(1).build();
    }
}