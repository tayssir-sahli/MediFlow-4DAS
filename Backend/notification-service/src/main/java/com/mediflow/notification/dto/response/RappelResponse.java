package com.mediflow.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Rappel planifié la veille d'un rendez-vous")
public record RappelResponse(

        @Schema(example = "6745b2c1d4e5f6a7b8c9d0e2") String id,
        @Schema(example = "42") Long rdvId,
        @Schema(example = "12") Long patientId,
        @Schema(example = "2026-11-26T10:30:00") LocalDateTime dateHeure,
        @Schema(example = "false") boolean envoye) {
}
