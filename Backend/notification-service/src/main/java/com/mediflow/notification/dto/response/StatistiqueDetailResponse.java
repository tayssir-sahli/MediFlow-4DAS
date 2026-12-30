package com.mediflow.notification.dto.response;

import com.mediflow.notification.model.enums.TypeStatistique;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Compteur complet (avec sa clé : global, medecin-{id}...)")
public record StatistiqueDetailResponse(

        @Schema(example = "6745b2c1d4e5f6a7b8c9d0e3") String id,
        @Schema(example = "ORDONNANCES_EMISES") TypeStatistique type,
        @Schema(example = "medecin-5") String cle,
        @Schema(description = "Jour (aaaa-mm-jj) pour RDV_PAR_JOUR, mois (aaaa-mm) sinon", example = "2026-11")
        String periode,
        @Schema(example = "42") long valeur) {
}
