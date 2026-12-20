package com.mediflow.dossier.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediflow.dossier.dto.request.ConsultationRequest;
import com.mediflow.dossier.exception.EvenementInvalideException;
import com.mediflow.dossier.service.DossierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsultationTermineeListener {

    public static final String TOPIC = "consultation.terminee";

    private final DossierService dossierService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = TOPIC)
    public void recevoir(String message) {
        ConsultationTermineeEvent event = lire(message);

        boolean ajoutee = dossierService.ajouterConsultationDeRendezVous(
                event.patientId(),
                event.rdvId(),
                new ConsultationRequest(event.dateConsultation(), event.diagnostic(), event.compteRendu()));

        if (ajoutee) {
            log.info("Consultation du rendez-vous {} ajoutée au dossier du patient {}",
                    event.rdvId(), event.patientId());
        } else {
            log.info("Rendez-vous {} déjà enregistré : événement ignoré", event.rdvId());
        }
    }

    private ConsultationTermineeEvent lire(String message) {
        ConsultationTermineeEvent event;
        try {
            event = objectMapper.readValue(message, ConsultationTermineeEvent.class);
        } catch (JsonProcessingException e) {
            // On ne transmet pas la cause : le message d'erreur de Jackson peut citer des données médicales
            throw new EvenementInvalideException("Message JSON illisible");
        }

        if (event.rdvId() == null || event.patientId() == null || event.dateConsultation() == null
                || event.diagnostic() == null || event.diagnostic().isBlank()) {
            throw new EvenementInvalideException(
                    "Champs obligatoires manquants (rdvId, patientId, dateConsultation, diagnostic)");
        }
        return event;
    }
}
