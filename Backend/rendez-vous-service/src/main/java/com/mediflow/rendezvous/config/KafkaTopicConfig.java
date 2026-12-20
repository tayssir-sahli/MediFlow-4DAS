package com.mediflow.rendezvous.config;

import com.mediflow.rendezvous.messaging.ConsultationEventPublisher;
import com.mediflow.rendezvous.messaging.RdvEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    /** Topic asynchrone vers dossier-médical (consultation terminée). */
    @Bean
    public NewTopic consultationTerminee() {
        return TopicBuilder.name(ConsultationEventPublisher.TOPIC).partitions(1).replicas(1).build();
    }

    /** Topic asynchrone vers notification-service (rendez-vous créé). */
    @Bean
    public NewTopic rdvCree() {
        return TopicBuilder.name(RdvEventPublisher.TOPIC_RDV_CREE).partitions(1).replicas(1).build();
    }

    /** Topic asynchrone vers notification-service (rendez-vous annulé). */
    @Bean
    public NewTopic rdvAnnule() {
        return TopicBuilder.name(RdvEventPublisher.TOPIC_RDV_ANNULE).partitions(1).replicas(1).build();
    }
}
