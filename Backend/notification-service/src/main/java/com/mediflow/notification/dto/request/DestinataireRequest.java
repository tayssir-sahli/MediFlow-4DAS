package com.mediflow.notification.dto.request;

import com.mediflow.notification.model.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Coordonnées d'un destinataire de notifications")
public record DestinataireRequest(

        @Schema(example = "patient12@mediflow.tn") @NotBlank @Email String email,
        @Schema(example = "Sami Ben Ali") @NotBlank String nom,
        @Schema(example = "PATIENT") @NotNull Role role) {
}
