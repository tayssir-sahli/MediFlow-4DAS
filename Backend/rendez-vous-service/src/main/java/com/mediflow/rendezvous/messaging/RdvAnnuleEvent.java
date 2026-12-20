package com.mediflow.rendezvous.messaging;

import java.time.LocalDateTime;

/**
 * Publié sur le topic {@code rdv.annule} après une annulation réussie.
 * La structure correspond au {@code RdvEvent} attendu par notification-service.
 */
public record RdvAnnuleEvent(
        Long rdvId,
        Long patientId,
        Long medecinId,
        LocalDateTime dateHeure,
        Long annulePar,     // id de l'utilisateur qui a annulé
        String motif        // motif d'annulation
) {}
