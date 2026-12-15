package com.mediflow.pharmacie.dto.request;

import jakarta.validation.constraints.Min;

public record StockUpdateRequest(
        @Min(0) int quantite,
        @Min(0) Integer seuilAlerte) {
}
