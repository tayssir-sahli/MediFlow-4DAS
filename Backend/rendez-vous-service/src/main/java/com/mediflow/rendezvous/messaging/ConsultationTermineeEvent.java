package com.mediflow.rendezvous.messaging;

import java.time.LocalDateTime;

/** Message publié dans le topic consultation.terminee. Les noms des champs font partie du contrat. */
public record ConsultationTermineeEvent(
        Long rdvId,
        Long patientId,
        Long medecinId,
        LocalDateTime dateConsultation,
        String diagnostic,
        String compteRendu) {
}
