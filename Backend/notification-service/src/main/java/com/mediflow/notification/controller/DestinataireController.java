package com.mediflow.notification.controller;

import com.mediflow.notification.dto.request.DestinataireRequest;
import com.mediflow.notification.dto.response.DestinataireResponse;
import com.mediflow.notification.exception.ApiError;
import com.mediflow.notification.model.enums.Role;
import com.mediflow.notification.service.DestinataireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notifications_service/destinataires")
@RequiredArgsConstructor
@Tag(name = "Destinataires",
        description = "Copie locale de l'email, du nom et du rôle des utilisateurs, remplie par l'événement "
                + "user.registered. Sert à savoir à qui envoyer les emails et les alertes par rôle.")
public class DestinataireController {

    private final DestinataireService destinataireService;

    @GetMapping
    @Operation(summary = "Lister les destinataires", description = "Filtre facultatif par rôle. Rôle prévu : ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des destinataires"),
            @ApiResponse(responseCode = "400", description = "Rôle invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<DestinataireResponse> getDestinataires(
            @Parameter(description = "Rôle (facultatif)", example = "MEDECIN") @RequestParam(required = false) Role role) {
        return destinataireService.getDestinataires(role);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Consulter un destinataire")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destinataire trouvé"),
            @ApiResponse(responseCode = "404", description = "Destinataire introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public DestinataireResponse getDestinataire(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @PathVariable Long userId) {
        return destinataireService.getDestinataire(userId);
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Créer ou modifier un destinataire",
            description = "Normalement fait automatiquement à la réception de user.registered. "
                    + "Utile pour corriger un email ou pour tester sans Kafka.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destinataire enregistré"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public DestinataireResponse enregistrer(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @PathVariable Long userId,
            @Valid @RequestBody DestinataireRequest request) {
        return destinataireService.enregistrer(userId, request);
    }

    @PostMapping("/{userId}/synchroniser")
    @Operation(summary = "Synchroniser un destinataire avec le service Utilisateurs",
            description = "Communication synchrone : appel OpenFeign à user-service (trouvé par son nom Eureka), "
                    + "avec reprises et circuit breaker Resilience4j. Met à jour l'email, le nom et le rôle.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destinataire synchronisé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable dans user-service",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Jeton absent ou refusé par user-service",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "503", description = "Service Utilisateurs indisponible",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public DestinataireResponse synchroniser(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @PathVariable Long userId) {
        return destinataireService.synchroniser(userId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un destinataire")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Destinataire supprimé"),
            @ApiResponse(responseCode = "404", description = "Destinataire introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void supprimer(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @PathVariable Long userId) {
        destinataireService.supprimer(userId);
    }
}
