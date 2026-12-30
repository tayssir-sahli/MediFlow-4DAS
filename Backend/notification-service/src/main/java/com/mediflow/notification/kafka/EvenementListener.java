package com.mediflow.notification.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediflow.notification.event.FactureEvent;
import com.mediflow.notification.event.MedicamentDelivreEvent;
import com.mediflow.notification.event.OrdonnanceEmiseEvent;
import com.mediflow.notification.event.RdvEvent;
import com.mediflow.notification.event.StockFaibleEvent;
import com.mediflow.notification.event.Topics;
import com.mediflow.notification.event.UserRegisteredEvent;
import com.mediflow.notification.service.EvenementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Écoute les topics Kafka des autres microservices.
 * Les messages arrivent en JSON (texte) : chaque service producteur reste libre de sa sérialisation.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EvenementListener {

    private final EvenementService service;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = Topics.USER_REGISTERED)
    public void onUserRegistered(String json) {
        lire(json, UserRegisteredEvent.class, Topics.USER_REGISTERED).ifPresent(service::traiterUserRegistered);
    }

    @KafkaListener(topics = Topics.RDV_CREE)
    public void onRdvCree(String json) {
        lire(json, RdvEvent.class, Topics.RDV_CREE).ifPresent(service::traiterRdvCree);
    }

    @KafkaListener(topics = Topics.RDV_ANNULE)
    public void onRdvAnnule(String json) {
        lire(json, RdvEvent.class, Topics.RDV_ANNULE).ifPresent(service::traiterRdvAnnule);
    }

    @KafkaListener(topics = Topics.CONSULTATION_TERMINEE)
    public void onConsultationTerminee(String json) {
        lire(json, RdvEvent.class, Topics.CONSULTATION_TERMINEE).ifPresent(service::traiterConsultationTerminee);
    }

    @KafkaListener(topics = Topics.ORDONNANCE_EMISE)
    public void onOrdonnanceEmise(String message) {
        try {
            JsonNode racine = objectMapper.readTree(message);
            JsonNode donnees = racine.has("payload") ? racine.get("payload") : racine;
            OrdonnanceEmiseEvent event = objectMapper.treeToValue(donnees, OrdonnanceEmiseEvent.class);
            service.traiterOrdonnanceEmise(event);
        } catch (JsonProcessingException e) {
            log.warn("Message ordonnance.emise ignoré : JSON invalide ({})", e.getMessage());
        }
    }

    @KafkaListener(topics = Topics.MEDICAMENT_DELIVRE)
    public void onMedicamentDelivre(String json) {
        lire(json, MedicamentDelivreEvent.class, Topics.MEDICAMENT_DELIVRE)
                .ifPresent(service::traiterMedicamentDelivre);
    }

    @KafkaListener(topics = Topics.STOCK_FAIBLE)
    public void onStockFaible(String json) {
        lire(json, StockFaibleEvent.class, Topics.STOCK_FAIBLE).ifPresent(service::traiterStockFaible);
    }

    @KafkaListener(topics = Topics.FACTURE_CREEE)
    public void onFactureCreee(String json) {
        lire(json, FactureEvent.class, Topics.FACTURE_CREEE).ifPresent(service::traiterFactureCreee);
    }

    @KafkaListener(topics = Topics.PAIEMENT_CONFIRME)
    public void onPaiementConfirme(String json) {
        lire(json, FactureEvent.class, Topics.PAIEMENT_CONFIRME).ifPresent(service::traiterPaiementConfirme);
    }

    /** Un message illisible est journalisé et ignoré : le réessayer ne le rendrait pas lisible. */
    private <T> Optional<T> lire(String json, Class<T> type, String topic) {
        try {
            return Optional.of(objectMapper.readValue(json, type));
        } catch (JsonProcessingException e) {
            log.warn("Message illisible ignoré sur {} : {}", topic, json);
            return Optional.empty();
        }
    }
}
