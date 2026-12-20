package com.mediflow.notification.config;

import com.mediflow.notification.event.Topics;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Création des topics au démarrage (les autres services peuvent publier tout de suite) et
 * gestion des erreurs de consommation : 3 nouvelles tentatives à 1 seconde d'intervalle,
 * puis l'événement est journalisé et ignoré pour ne pas bloquer le topic.
 */
@Slf4j
@Configuration
public class KafkaConfig {

    @Bean
    public CommonErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(
                (enregistrement, erreur) -> log.error("Événement abandonné après 3 tentatives : topic={}, valeur={}",
                        enregistrement.topic(), enregistrement.value(), erreur),
                new FixedBackOff(1000L, 3));
    }

    /** Crée les 9 topics s'ils n'existent pas (1 partition, 1 réplique : un seul broker en local). */
    @Bean
    public KafkaAdmin.NewTopics topicsMediflow() {
        return new KafkaAdmin.NewTopics(Topics.TOUS.stream()
                .map(nom -> TopicBuilder.name(nom).partitions(1).replicas(1).build())
                .toArray(NewTopic[]::new));
    }
}
