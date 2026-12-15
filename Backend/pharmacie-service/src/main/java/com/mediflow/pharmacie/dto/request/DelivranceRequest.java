package com.mediflow.pharmacie.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Pour l'instant les lignes sont envoyees dans la requete.
 * Plus tard : elles viendront de l'ordonnance (Feign vers le service Ordonnances, via ordonnanceCode).
 */
public record DelivranceRequest(
        @NotNull Long pharmacieId,
        @NotBlank String ordonnanceCode,
        @NotEmpty @Valid List<LigneDelivranceRequest> lignes) {
}
