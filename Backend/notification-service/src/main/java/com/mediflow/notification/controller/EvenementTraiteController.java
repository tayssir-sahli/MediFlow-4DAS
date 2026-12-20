package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.EvenementTraiteResponse;
import com.mediflow.notification.service.EvenementTraiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notifications_service/evenements-traites")
@RequiredArgsConstructor
@Tag(name = "Événements traités",
        description = "Journal des événements Kafka déjà traités : un événement reçu deux fois n'est traité qu'une fois.")
public class EvenementTraiteController {

    private final EvenementTraiteService evenementTraiteService;

    @GetMapping
    @Operation(summary = "Lister les événements traités",
            description = "Du plus récent au plus ancien. Rôle prévu : ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des événements traités")
    public List<EvenementTraiteResponse> getEvenementsTraites() {
        return evenementTraiteService.getEvenementsTraites();
    }
}
