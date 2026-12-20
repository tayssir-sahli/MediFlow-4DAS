package com.mediflow.notification.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Format uniforme des erreurs de l'API")
public record ApiError(

        @Schema(example = "2026-11-25T09:15:00") LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String error,
        @Schema(example = "Notification introuvable : 6745b2c1d4e5f6a7b8c9d0e1") String message,
        @Schema(example = "/notifications/6745b2c1d4e5f6a7b8c9d0e1/lue") String path,
        @Schema(description = "Détail des paramètres invalides (erreurs 400 uniquement)") List<String> details) {
}
