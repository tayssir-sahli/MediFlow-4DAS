package com.mediflow.rendezvous.dto.response;

import com.mediflow.rendezvous.model.enums.StatutRendezVous;

import java.time.LocalDateTime;

public record RendezVousResponse(
        Long id,
        Long patientId,
        Long medecinId,
        LocalDateTime dateHeure,
        String motif,
        String motifAnnulation,
        StatutRendezVous statut,
        DisponibiliteResponse disponibilite
) {}
