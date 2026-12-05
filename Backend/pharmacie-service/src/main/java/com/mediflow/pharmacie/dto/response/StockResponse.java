package com.mediflow.pharmacie.dto.response;

import com.mediflow.pharmacie.model.enums.NiveauStock;

public record StockResponse(
        Long medicamentId,
        String nom,
        int quantite,
        int seuilAlerte,
        NiveauStock niveau) {
}
