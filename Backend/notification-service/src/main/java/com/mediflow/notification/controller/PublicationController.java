package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.PublicationResponse;
import com.mediflow.notification.exception.ApiError;
import com.mediflow.notification.service.PublicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/notifications_service/evenements")
@RequiredArgsConstructor
@Tag(name = "Événements Kafka (démo)",
        description = "Publie un événement dans Kafka comme le ferait un autre microservice. Le service le "
                + "consomme aussitôt (communication asynchrone) : vérifier ensuite GET /notifications?userId=12.")
public class PublicationController {

    private final PublicationService publicationService;

    @PostMapping("/{topic}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Publier un événement sur un topic Kafka",
            description = "Topics : user.registered, rdv.cree, rdv.annule, consultation.terminee, ordonnance.emise, "
                    + "medicament.delivre, stock.faible, facture.creee, paiement.confirme. "
                    + "Le format de chaque événement est décrit dans le README du service.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = {
            @ExampleObject(name = "rdv.cree",
                    value = "{\"rdvId\": 42, \"patientId\": 12, \"medecinId\": 5, \"dateHeure\": \"2026-12-20T10:30:00\"}"),
            @ExampleObject(name = "user.registered",
                    value = "{\"userId\": 12, \"email\": \"sara@mail.com\", \"nom\": \"Sara\", \"role\": \"PATIENT\"}"),
            @ExampleObject(name = "ordonnance.emise",
                    value = "{\"ordonnanceId\": 101, \"code\": \"ORD-7F3K\", \"patientId\": 12, \"medecinId\": 5}"),
            @ExampleObject(name = "stock.faible",
                    value = "{\"stockId\": 7, \"pharmacieId\": 3, \"pharmacienId\": 30, \"medicament\": \"Doliprane 500\", "
                            + "\"quantite\": 4, \"seuilMinimum\": 10}"),
            @ExampleObject(name = "facture.creee",
                    value = "{\"factureId\": 9, \"numero\": \"F-2026-0009\", \"patientId\": 12, \"montant\": 60.000}")
    }))
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Événement publié dans Kafka"),
            @ApiResponse(responseCode = "400", description = "Topic inconnu ou JSON invalide",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "503", description = "Kafka indisponible",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PublicationResponse publier(
            @Parameter(description = "Nom du topic", example = "rdv.cree") @PathVariable String topic,
            @RequestBody Map<String, Object> evenement) {
        return publicationService.publier(topic, evenement);
    }
}
