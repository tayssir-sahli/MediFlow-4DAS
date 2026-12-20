package com.mediflow.rendezvous.controller;

import com.mediflow.rendezvous.dto.TerminerConsultationRequest;
import com.mediflow.rendezvous.dto.request.AnnulationRequest;
import com.mediflow.rendezvous.dto.request.RendezVousRequest;
import com.mediflow.rendezvous.dto.response.RendezVousResponse;
import com.mediflow.rendezvous.service.RendezVousService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Réservation, annulation et suivi des rendez-vous.
 * Préfixe : /rendez-vous
 * Via Gateway : /api/rendez-vous/**
 */
@RestController
@RequestMapping("/rendez-vous")
@Tag(name = "Rendez-Vous", description = "Réservation, annulation et suivi des rendez-vous")
public class RendezVousController {

    private final RendezVousService service;

    public RendezVousController(RendezVousService service) {
        this.service = service;
    }

    @Operation(summary = "Réserver un rendez-vous (PATIENT)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RendezVousResponse reserver(@Valid @RequestBody RendezVousRequest request) {
        return service.reserverRendezVous(request);
    }

    @Operation(summary = "Annuler un rendez-vous avec motif (PATIENT ou MEDECIN)")
    @PatchMapping("/{rendezVousId}/annuler")
    public RendezVousResponse annuler(@PathVariable Long rendezVousId,
                                      @Valid @RequestBody AnnulationRequest request) {
        return service.annulerRendezVous(rendezVousId, request);
    }

    @Operation(summary = "Confirmer un rendez-vous en attente (MEDECIN)")
    @PatchMapping("/{rendezVousId}/confirmer")
    public RendezVousResponse confirmer(@PathVariable Long rendezVousId) {
        return service.confirmerRendezVous(rendezVousId);
    }

 /*   @Operation(summary = "Marquer un rendez-vous comme terminé (MEDECIN)")
    @PatchMapping("/{rendezVousId}/terminer")
    public RendezVousResponse terminer(@PathVariable Long rendezVousId) {
        return service.terminerRendezVous(rendezVousId);
    }*/

    //communication a synchrone avec microserice dossierMedical
    @Operation(summary = "Marquer un rendez-vous comme terminé (MEDECIN) ",
    description = "notification envoyé a dossier medical")
    @PatchMapping("/{id}/terminer")
    public RendezVousResponse terminer(@PathVariable Long id,
                                       @Valid @RequestBody TerminerConsultationRequest request) {
        return service.terminer(id, request);
    }

    @Operation(summary = "Détail d'un rendez-vous")
    @GetMapping("/{rendezVousId}")
    public RendezVousResponse detail(@PathVariable Long rendezVousId) {
        return service.obtenirRendezVous(rendezVousId);
    }

    @Operation(summary = "Agenda du patient (tous ses rendez-vous)")
    @GetMapping("/patients/{patientId}")
    public List<RendezVousResponse> agendaPatient(@PathVariable Long patientId) {
        return service.agendaPatient(patientId);
    }

    @Operation(summary = "Agenda du médecin (tous ses rendez-vous)")
    @GetMapping("/medecins/{medecinId}")
    public List<RendezVousResponse> agendaMedecin(@PathVariable Long medecinId) {
        return service.rendezVousMedecin(medecinId);
    }



}
