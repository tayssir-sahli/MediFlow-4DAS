package com.mediflow.pharmacie.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LigneDelivranceRequest(
        @NotNull Long medicamentId,
        @Min(1) int quantite) {
}
