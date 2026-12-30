package com.mediflow.notification.dto.response;

import com.mediflow.notification.model.enums.Canal;
import com.mediflow.notification.model.enums.TypeNotification;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Notification d'un utilisateur")
public record NotificationResponse(

        @Schema(example = "6745b2c1d4e5f6a7b8c9d0e1") String id,
        @Schema(example = "12") Long userId,
        @Schema(example = "ORDONNANCE_EMISE") TypeNotification type,
        @Schema(example = "Nouvelle ordonnance") String titre,
        @Schema(example = "Votre ordonnance ORD-7F3K est disponible. Présentez ce code à votre pharmacie.")
        String message,
        @Schema(example = "APP") Canal canal,
        @Schema(example = "false") boolean lue,
        @Schema(example = "2026-11-25T10:30:00") LocalDateTime dateEnvoi) {
}
