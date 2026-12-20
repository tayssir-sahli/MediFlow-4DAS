package com.mediflow.rendezvous.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Communication ASYNCHRONE : rendez-vous-service → Kafka → notification-service.
 *
 * Publie les événements {@code rdv.cree} et {@code rdv.annule}.
 * L'envoi est déclenché après le commit de la transaction (@Transactional) pour
 * garantir qu'un événement n'est jamais publié pour un rendez-vous non persisté.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RdvEventPublisher {

    public static final String TOPIC_RDV_CREE   = "rdv.cree";
    public static final String TOPIC_RDV_ANNULE = "rdv.annule";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /** Publie un événement de création de rendez-vous. */
    public void publierRdvCree(RdvCreeEvent event) {
        publierApresCommit(TOPIC_RDV_CREE, String.valueOf(event.rdvId()), event);
    }

    /** Publie un événement d'annulation de rendez-vous. */
    public void publierRdvAnnule(RdvAnnuleEvent event) {
        publierApresCommit(TOPIC_RDV_ANNULE, String.valueOf(event.rdvId()), event);
    }

    // -------------------------------------------------------------------------

    private void publierApresCommit(String topic, String cle, Object event) {
        String json = versJson(event);

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            // On attend le commit : un rollback ne doit pas produire d'événement.
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoyer(topic, cle, json);
                }
            });
        } else {
            envoyer(topic, cle, json);
        }
    }

    private void envoyer(String topic, String cle, String json) {
        kafkaTemplate.send(topic, cle, json).whenComplete((result, erreur) -> {
            if (erreur != null) {
                log.error("Échec de l'envoi sur {} (rdvId={})", topic, cle, erreur);
            } else {
                log.info("Événement publié sur {} (rdvId={})", topic, cle);
            }
        });
    }

    private String versJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible de sérialiser l'événement en JSON", e);
        }
    }
}
