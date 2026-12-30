package com.mediflow.rendezvous.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Annulation d'un rendez-vous (patient ou médecin) avec motif obligatoire.
 */
public record AnnulationRequest(

        @NotBlank(message = "Le motif d'annulation est obligatoire")
        @Size(max = 500, message = "Le motif ne peut pas dépasser 500 caractères")
        String motifAnnulation
) {}
