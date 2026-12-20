package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.StatistiqueDetailResponse;
import com.mediflow.notification.exception.ApiError;
import com.mediflow.notification.model.enums.TypeStatistique;
import com.mediflow.notification.service.StatistiqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notifications_service/statistiques")
@RequiredArgsConstructor
@Tag(name = "Statistiques",
        description = "Tous les compteurs des tableaux de bord (global, par médecin...), incrémentés à chaque événement.")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    @GetMapping
    @Operation(summary = "Lister tous les compteurs",
            description = "Filtres facultatifs par type et par clé. Rôle prévu : ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des compteurs"),
            @ApiResponse(responseCode = "400", description = "Type invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<StatistiqueDetailResponse> getStatistiques(
            @Parameter(description = "Type de compteur (facultatif)", example = "RDV_PAR_JOUR")
            @RequestParam(required = false) TypeStatistique type,
            @Parameter(description = "Clé : global ou medecin-{id} (facultatif)", example = "global")
            @RequestParam(required = false) String cle) {
        return statistiqueService.getToutesLesStatistiques(type, cle);
    }
}
