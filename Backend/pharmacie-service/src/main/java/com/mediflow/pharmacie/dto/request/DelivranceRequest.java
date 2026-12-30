package com.mediflow.pharmacie.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Demande de délivrance : les médicaments sont lus dans l'ordonnance")
public record DelivranceRequest(
        @Schema(description = "Identifiant de la pharmacie", example = "1") @NotNull Long pharmacieId,
        @Schema(description = "Code de l'ordonnance (scanné ou saisi)", example = "ORD-001") @NotBlank String ordonnanceCode,
@Schema(description = "Identifiant du pharmacien (facultatif) : destinataire des alertes de stock faible", example = "30") Long pharmacienId)
        {
}