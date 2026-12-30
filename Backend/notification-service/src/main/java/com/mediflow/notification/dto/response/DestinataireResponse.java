package com.mediflow.notification.dto.response;

import com.mediflow.notification.model.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Destinataire connu du service (copie locale alimentée par user.registered)")
public record DestinataireResponse(

        @Schema(example = "12") Long userId,
        @Schema(example = "patient12@mediflow.tn") String email,
        @Schema(example = "Sami Ben Ali") String nom,
        @Schema(example = "PATIENT") Role role) {
}
