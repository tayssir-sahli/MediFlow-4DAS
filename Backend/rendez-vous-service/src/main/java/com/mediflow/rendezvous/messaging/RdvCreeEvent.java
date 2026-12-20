package com.mediflow.rendezvous.messaging;

import java.time.LocalDateTime;

/**
 * Publié sur le topic {@code rdv.cree} après une réservation réussie.
 * La structure correspond au {@code RdvEvent} attendu par notification-service.
 */
public record RdvCreeEvent(
        Long rdvId,
        Long patientId,
        Long medecinId,
        LocalDateTime dateHeure,
        Long annulePar,   // null pour rdv.cree
        String motif      // null pour rdv.cree
) {}
