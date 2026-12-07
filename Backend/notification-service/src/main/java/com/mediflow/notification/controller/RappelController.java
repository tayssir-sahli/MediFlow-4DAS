package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.MiseAJourResponse;
import com.mediflow.notification.dto.response.RappelResponse;
import com.mediflow.notification.exception.ApiError;
import com.mediflow.notification.service.RappelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/notifications_service/rappels")
@RequiredArgsConstructor
@Tag(name = "Rappels de rendez-vous",
        description = "Rappels créés à la réception de rdv.cree, supprimés à rdv.annule, "
                + "et envoyés chaque jour à 18h pour les rendez-vous du lendemain.")
public class RappelController {

    private final RappelService rappelService;

    @GetMapping
    @Operation(summary = "Lister les rappels planifiés",
            description = "Triés par date du rendez-vous. Filtre facultatif : envoyés ou non. Rôle prévu : ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des rappels")
    public List<RappelResponse> getRappels(
            @Parameter(description = "true = déjà envoyés, false = en attente (facultatif)", example = "false")
            @RequestParam(required = false) Boolean envoye) {
        return rappelService.getRappels(envoye);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un rappel")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rappel trouvé"),
            @ApiResponse(responseCode = "404", description = "Rappel introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public RappelResponse getRappel(@Parameter(description = "Identifiant du rappel") @PathVariable String id) {
        return rappelService.getRappel(id);
    }

    @PostMapping("/envoi")
    @Operation(summary = "Envoyer maintenant les rappels du lendemain",
            description = "Lance à la demande le traitement prévu chaque jour à 18h (utile pour une démonstration).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nombre de rappels envoyés"),
            @ApiResponse(responseCode = "400", description = "Date invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public MiseAJourResponse envoyerRappels(
            @Parameter(description = "Jour de référence : les rappels du lendemain sont envoyés", example = "2026-11-25")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return new MiseAJourResponse(rappelService.envoyerRappelsDuLendemain(date));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un rappel")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Rappel supprimé"),
            @ApiResponse(responseCode = "404", description = "Rappel introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void supprimer(@Parameter(description = "Identifiant du rappel") @PathVariable String id) {
        rappelService.supprimer(id);
    }
}
