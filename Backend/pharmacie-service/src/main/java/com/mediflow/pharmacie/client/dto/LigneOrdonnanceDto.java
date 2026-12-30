package com.mediflow.pharmacie.client.dto;

public record LigneOrdonnanceDto(
        Long medicamentId,
        String medicamentNom,
        Integer quantite) {
}