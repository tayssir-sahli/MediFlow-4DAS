package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.CompteurResponse;
import com.mediflow.notification.dto.response.MiseAJourResponse;
import com.mediflow.notification.dto.response.NotificationResponse;
import com.mediflow.notification.dto.response.StatistiqueResponse;
import com.mediflow.notification.exception.ApiError;
import com.mediflow.notification.service.NotificationService;
import com.mediflow.notification.service.StatistiqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notifications_service/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications & Dashboard",
        description = "Notifications des utilisateurs et statistiques des tableaux de bord. Les nouvelles "
                + "notifications sont aussi poussées en temps réel sur le WebSocket /ws, "
                + "destination /topic/notifications/{userId}.")
public class NotificationController {

    private final NotificationService notificationService;
    private final StatistiqueService statistiqueService;

    // ---------- Notifications ----------

    @GetMapping
    @Operation(summary = "Lister les notifications d'un utilisateur",
            description = "De la plus récente à la plus ancienne. Rôle prévu : l'utilisateur lui-même.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des notifications"),
            @ApiResponse(responseCode = "400", description = "Paramètre userId manquant ou invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<NotificationResponse> getNotifications(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @RequestParam Long userId) {
        return notificationService.getNotifications(userId);
    }

    @GetMapping("/non-lues/count")
    @Operation(summary = "Compter les notifications non lues", description = "Le chiffre affiché sur la cloche.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nombre de notifications non lues"),
            @ApiResponse(responseCode = "400", description = "Paramètre userId manquant ou invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public CompteurResponse compterNonLues(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @RequestParam Long userId) {
        return notificationService.compterNonLues(userId);
    }

    @PatchMapping("/{id}/lue")
    @Operation(summary = "Marquer une notification comme lue")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue"),
            @ApiResponse(responseCode = "404", description = "Notification introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public NotificationResponse marquerCommeLue(
            @Parameter(description = "Identifiant de la notification") @PathVariable String id) {
        return notificationService.marquerCommeLue(id);
    }

    @PatchMapping("/lues")
    @Operation(summary = "Tout marquer comme lu", description = "Marque toutes les notifications d'un utilisateur.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nombre de notifications modifiées"),
            @ApiResponse(responseCode = "400", description = "Paramètre userId manquant ou invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public MiseAJourResponse marquerToutesCommeLues(
            @Parameter(description = "Identifiant de l'utilisateur", example = "12") @RequestParam Long userId) {
        return notificationService.marquerToutesCommeLues(userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une notification")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Notification supprimée"),
            @ApiResponse(responseCode = "404", description = "Notification introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void supprimer(@Parameter(description = "Identifiant de la notification") @PathVariable String id) {
        notificationService.supprimer(id);
    }

    // ---------- Tableaux de bord ----------

    @GetMapping("/stats/admin")
    @Operation(summary = "Statistiques globales", description = "Tableau de bord de l'administrateur. Rôle prévu : ADMIN.")
    @ApiResponse(responseCode = "200", description = "Compteurs de toute la plateforme")
    public List<StatistiqueResponse> getStatistiquesAdmin() {
        return statistiqueService.getStatistiquesAdmin();
    }

    @GetMapping("/stats/medecin/{medecinId}")
    @Operation(summary = "Statistiques d'un médecin",
            description = "Ses rendez-vous par jour et ses ordonnances par mois. Rôle prévu : MEDECIN (lui-même).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compteurs du médecin"),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<StatistiqueResponse> getStatistiquesMedecin(
            @Parameter(description = "Identifiant du médecin", example = "5") @PathVariable Long medecinId) {
        return statistiqueService.getStatistiquesMedecin(medecinId);
    }
}
