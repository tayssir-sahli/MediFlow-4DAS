package com.mediflow.notification.dto.response;

import com.mediflow.notification.model.enums.TypeStatistique;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Compteur d'un tableau de bord pour une période")
public record StatistiqueResponse(

        @Schema(example = "ORDONNANCES_EMISES") TypeStatistique type,
        @Schema(description = "Jour (aaaa-mm-jj) pour RDV_PAR_JOUR, mois (aaaa-mm) sinon", example = "2026-11")
        String periode,
        @Schema(example = "42") long valeur) {
}
