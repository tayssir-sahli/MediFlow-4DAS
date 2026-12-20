package com.mediflow.pharmacie.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediflow.pharmacie.event.MedicamentDelivreEvent;
import com.mediflow.pharmacie.event.StockFaibleEvent;
import com.mediflow.pharmacie.event.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Envoie les événements sur Kafka, en JSON (texte), APRÈS la validation de la transaction :
 * si la délivrance est annulée, rien n'est publié.
 */
@Component
public class EvenementKafkaPublisher {

    private static final Logger log = LoggerFactory.getLogger(EvenementKafkaPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EvenementKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMedicamentDelivre(MedicamentDelivreEvent event) {
        envoyer(Topics.MEDICAMENT_DELIVRE, String.valueOf(event.delivranceId()), event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStockFaible(StockFaibleEvent event) {
        envoyer(Topics.STOCK_FAIBLE, String.valueOf(event.stockId()), event);
    }

    /** Une panne de Kafka ne doit jamais faire échouer l'opération métier : on journalise l'erreur. */
    private void envoyer(String topic, String cle, Object event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, cle, json).whenComplete((resultat, erreur) -> {
                if (erreur != null) {
                    log.error("Echec d'envoi sur {} : {}", topic, erreur.toString());
                } else {
                    log.info("Evenement envoye sur {} : {}", topic, json);
                }
            });
        } catch (JsonProcessingException | RuntimeException e) {
            log.error("Impossible de publier sur {} : {}", topic, e.toString());
        }
    }
}