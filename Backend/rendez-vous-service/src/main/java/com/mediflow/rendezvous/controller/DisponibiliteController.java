package com.mediflow.rendezvous.controller;

import com.mediflow.rendezvous.dto.request.DisponibiliteRequest;
import com.mediflow.rendezvous.dto.response.DisponibiliteResponse;
import com.mediflow.rendezvous.service.RendezVousService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Gestion des disponibilités (créneaux de consultation).
 * Préfixe : /disponibilites
 * Via Gateway : /api/rendez-vous/disponibilites/**
 */
@RestController
@RequestMapping("/rendez-vous/disponibilites")
@Tag(name = "Disponibilités", description = "Gestion des créneaux de consultation du médecin")
public class DisponibiliteController {

    private final RendezVousService service;

    public DisponibiliteController(RendezVousService service) {
        this.service = service;
    }

    @Operation(summary = "Définir un créneau de consultation (MEDECIN)")
    @PostMapping("/medecins/{medecinId}")
    @ResponseStatus(HttpStatus.CREATED)
    public DisponibiliteResponse ajouterDisponibilite(@PathVariable Long medecinId,
                                                       @Valid @RequestBody DisponibiliteRequest request) {
        return service.ajouterDisponibilite(medecinId, request);
    }

    @Operation(summary = "Supprimer un créneau libre (MEDECIN)")
    @DeleteMapping("/medecins/{medecinId}/{disponibiliteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerDisponibilite(@PathVariable Long medecinId,
                                       @PathVariable Long disponibiliteId) {
        service.supprimerDisponibilite(medecinId, disponibiliteId);
    }

    @Operation(summary = "Agenda complet d'un médecin (tous les créneaux)")
    @GetMapping("/medecins/{medecinId}")
    public List<DisponibiliteResponse> agendaMedecin(@PathVariable Long medecinId) {
        return service.agendaMedecin(medecinId);
    }

    @Operation(summary = "Créneaux libres d'un médecin (disponibles à la réservation)")
    @GetMapping("/medecins/{medecinId}/libres")
    public List<DisponibiliteResponse> creneauxLibres(@PathVariable Long medecinId) {
        return service.creneauxLibres(medecinId);
    }
}
