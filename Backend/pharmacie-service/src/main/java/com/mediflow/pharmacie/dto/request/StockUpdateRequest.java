package com.mediflow.pharmacie.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;

public record StockUpdateRequest(
        @Min(0) int quantite,
        @Min(0) Integer seuilAlerte,
        @Schema(description = "Identifiant du pharmacien (facultatif) : destinataire des alertes de stock faible",
                example = "30") Long pharmacienId)
{
}
