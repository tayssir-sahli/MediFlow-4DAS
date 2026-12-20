package com.mediflow.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Événement Kafka déjà traité (garantit l'idempotence)")
public record EvenementTraiteResponse(

        @Schema(example = "rdv.cree:42") String cle,
        @Schema(example = "2026-11-25T10:30:00") LocalDateTime dateTraitement) {
}
