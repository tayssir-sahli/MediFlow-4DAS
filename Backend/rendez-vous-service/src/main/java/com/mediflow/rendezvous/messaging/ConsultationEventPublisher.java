package com.mediflow.rendezvous.messaging;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsultationEventPublisher {

    public static final String TOPIC = "consultation.terminee";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publier(ConsultationTermineeEvent event) {
        String json = versJson(event);
        String cle = String.valueOf(event.rdvId());

        // Si une transaction est en cours, on n'envoie qu'après son succès (commit) :
        // on ne veut jamais annoncer une consultation terminée qui n'a pas été enregistrée.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoyer(cle, json);
                }
            });
        } else {
            envoyer(cle, json);
        }
    }

    private void envoyer(String cle, String json) {
        kafkaTemplate.send(TOPIC, cle, json).whenComplete((resultat, erreur) -> {
            if (erreur != null) {
                log.error("Échec de l'envoi de l'événement consultation.terminee (rdvId {})", cle, erreur);
            } else {
                log.info("Événement consultation.terminee envoyé (rdvId {})", cle);
            }
        });
    }

    private String versJson(ConsultationTermineeEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible de convertir l'événement en JSON", e);
        }
    }
}
