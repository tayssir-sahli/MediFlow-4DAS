package com.mediflow.pharmacie.dto.response;

public record LigneDelivranceResponse(
        Long medicamentId,
        int quantite) {
}
