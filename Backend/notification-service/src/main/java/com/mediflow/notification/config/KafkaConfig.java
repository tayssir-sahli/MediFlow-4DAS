package com.mediflow.notification.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Gestion des erreurs de consommation : 3 nouvelles tentatives à 1 seconde d'intervalle,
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
}
