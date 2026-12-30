package com.mediflow.rendezvous.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Réservation d'un rendez-vous par un patient.
 * Le patient choisit un médecin et un créneau libre (disponibiliteId).
 */
public record RendezVousRequest(

        @NotNull(message = "L'identifiant du patient est obligatoire")
        Long patientId,

        @NotNull(message = "L'identifiant du médecin est obligatoire")
        Long medecinId,

        @NotNull(message = "L'identifiant du créneau est obligatoire")
        Long disponibiliteId,

        @NotBlank(message = "Le motif est obligatoire")
        @Size(max = 500, message = "Le motif ne peut pas dépasser 500 caractères")
        String motif
) {}
