package com.mediflow.pharmacie.client.dto;

import java.time.LocalDate;
import java.util.List;

/** Ordonnance telle que renvoyée par ordonnance-service (seuls les champs utiles sont lus). */
public record OrdonnanceDto(
        Long idOrdonnance,
        String code,
        Long patientId,
        Long medecinId,
        LocalDate dateEmission,
        LocalDate dateExpiration,
        String statut,
        List<LigneOrdonnanceDto> lignes) {
}