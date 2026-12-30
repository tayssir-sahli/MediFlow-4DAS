package com.mediflow.pharmacie.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record DelivranceResponse(
        Long id,
        Long pharmacieId,
        String ordonnanceCode,
        LocalDateTime dateDelivrance,
        List<LigneDelivranceResponse> lignes,
        List<String> alertesStockFaible) {
}
