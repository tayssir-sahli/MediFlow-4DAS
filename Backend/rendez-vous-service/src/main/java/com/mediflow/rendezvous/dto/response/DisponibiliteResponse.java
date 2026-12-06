package com.mediflow.rendezvous.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record DisponibiliteResponse(
        Long id,
        Long medecinId,
        LocalDate date,
        LocalTime heureDebut,
        LocalTime heureFin,
        boolean libre
) {}
