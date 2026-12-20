package com.mediflow.dossier.messaging;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/** Copie locale du message publié par Rendez-vous. Les champs inconnus sont ignorés. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ConsultationTermineeEvent(
        Long rdvId,
        Long patientId,
        Long medecinId,
        LocalDateTime dateConsultation,
        String diagnostic,
        String compteRendu) {
}
