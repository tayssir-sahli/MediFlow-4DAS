package com.mediflow.rendezvous.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Création d'un créneau de disponibilité par un médecin.
 */
public record DisponibiliteRequest(

        @NotNull(message = "La date est obligatoire")
        LocalDate date,

        @NotNull(message = "L'heure de début est obligatoire")
        LocalTime heureDebut,

        @NotNull(message = "L'heure de fin est obligatoire")
        LocalTime heureFin
) {}
