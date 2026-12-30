package com.mediflow.rendezvous;

import com.mediflow.rendezvous.client.UserDto;
import com.mediflow.rendezvous.client.UserServiceClient;
import com.mediflow.rendezvous.dto.request.AnnulationRequest;
import com.mediflow.rendezvous.dto.request.DisponibiliteRequest;
import com.mediflow.rendezvous.dto.request.RendezVousRequest;
import com.mediflow.rendezvous.dto.response.DisponibiliteResponse;
import com.mediflow.rendezvous.dto.response.RendezVousResponse;
import com.mediflow.rendezvous.exception.ConflictException;
import com.mediflow.rendezvous.exception.ResourceNotFoundException;
import com.mediflow.rendezvous.mapper.RendezVousMapper;
import com.mediflow.rendezvous.messaging.ConsultationEventPublisher;
import com.mediflow.rendezvous.messaging.RdvEventPublisher;
import com.mediflow.rendezvous.model.Disponibilite;
import com.mediflow.rendezvous.model.RendezVous;
import com.mediflow.rendezvous.model.enums.StatutRendezVous;
import com.mediflow.rendezvous.repository.DisponibiliteRepository;
import com.mediflow.rendezvous.repository.RendezVousRepository;
import com.mediflow.rendezvous.service.impl.RendezVousServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RendezVousServiceTest {

    @Mock DisponibiliteRepository disponibiliteRepo;
    @Mock RendezVousRepository rendezVousRepo;
    @Mock RendezVousMapper mapper;

    // Mocks for the two communication layers added in this iteration
    @Mock ConsultationEventPublisher eventPublisher;
    @Mock UserServiceClient userServiceClient;
    @Mock RdvEventPublisher rdvEventPublisher;

    @InjectMocks
    RendezVousServiceImpl service;

    private Disponibilite disponibilite;

    // A stub active user returned by user-service (synchronous call)
    private final UserDto activeUser = new UserDto(1L, "Doe", "John", "john@test.com", "PATIENT", true);
    private final UserDto activeMedecin = new UserDto(10L, "Dupont", "Paul", "paul@test.com", "MEDECIN", true);

    @BeforeEach
    void setup() {
        disponibilite = new Disponibilite();
        disponibilite.setId(1L);
        disponibilite.setMedecinId(10L);
        disponibilite.setDate(LocalDate.now().plusDays(1));
        disponibilite.setHeureDebut(LocalTime.of(9, 0));
        disponibilite.setHeureFin(LocalTime.of(9, 30));
        disponibilite.setLibre(true);
    }

    // ---- Disponibilité ----

    @Test
    void ajouterDisponibilite_ok() {
        DisponibiliteRequest req = new DisponibiliteRequest(
                LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 30));

        when(disponibiliteRepo.existsByMedecinIdAndDateAndHeureDebut(any(), any(), any())).thenReturn(false);
        when(mapper.toDisponibilite(req)).thenReturn(disponibilite);
        when(disponibiliteRepo.save(disponibilite)).thenReturn(disponibilite);
        when(mapper.toDisponibiliteResponse(disponibilite)).thenReturn(
                new DisponibiliteResponse(1L, 10L, req.date(), req.heureDebut(), req.heureFin(), true));

        DisponibiliteResponse resp = service.ajouterDisponibilite(10L, req);
        assertThat(resp.libre()).isTrue();
        verify(disponibiliteRepo).save(disponibilite);
    }

    @Test
    void ajouterDisponibilite_doublon_lanceConflict() {
        DisponibiliteRequest req = new DisponibiliteRequest(
                LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 30));
        when(disponibiliteRepo.existsByMedecinIdAndDateAndHeureDebut(10L, req.date(), req.heureDebut()))
                .thenReturn(true);
        assertThatThrownBy(() -> service.ajouterDisponibilite(10L, req))
                .isInstanceOf(ConflictException.class);
    }

    // ---- Réservation ----

    @Test
    void reserver_ok() {
        RendezVousRequest req = new RendezVousRequest(1L, 10L, 1L, "Consultation générale");
        RendezVous rv = new RendezVous();
        rv.setId(100L);
        rv.setPatientId(1L);
        rv.setMedecinId(10L);
        rv.setStatut(StatutRendezVous.EN_ATTENTE);
        rv.setDisponibilite(disponibilite);

        // Stub synchronous call to user-service
        when(userServiceClient.getUtilisateur(1L)).thenReturn(activeUser);
        when(userServiceClient.getUtilisateur(10L)).thenReturn(activeMedecin);

        when(disponibiliteRepo.findByIdForUpdate(1L)).thenReturn(Optional.of(disponibilite));
        when(rendezVousRepo.save(any())).thenReturn(rv);
        when(mapper.toRendezVousResponse(rv)).thenReturn(
                new RendezVousResponse(100L, 1L, 10L, disponibilite.getDate().atTime(disponibilite.getHeureDebut()),
                        "Consultation générale", null, StatutRendezVous.EN_ATTENTE, null));

        RendezVousResponse resp = service.reserverRendezVous(req);
        assertThat(resp.statut()).isEqualTo(StatutRendezVous.EN_ATTENTE);
        assertThat(disponibilite.isLibre()).isFalse();

        // Async event must have been scheduled
        verify(rdvEventPublisher).publierRdvCree(any());
    }

    @Test
    void reserver_creneauIndisponible_lanceConflict() {
        disponibilite.setLibre(false);
        RendezVousRequest req = new RendezVousRequest(1L, 10L, 1L, "Motif");

        // Stub synchronous validation so we reach the slot check
        when(userServiceClient.getUtilisateur(1L)).thenReturn(activeUser);
        when(userServiceClient.getUtilisateur(10L)).thenReturn(activeMedecin);
        when(disponibiliteRepo.findByIdForUpdate(1L)).thenReturn(Optional.of(disponibilite));

        assertThatThrownBy(() -> service.reserverRendezVous(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("plus disponible");
    }

    @Test
    void reserver_creneauInexistant_lanceNotFound() {
        // Stub synchronous validation so we reach the slot lookup
        when(userServiceClient.getUtilisateur(1L)).thenReturn(activeUser);
        when(userServiceClient.getUtilisateur(10L)).thenReturn(activeMedecin);
        when(disponibiliteRepo.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserverRendezVous(new RendezVousRequest(1L, 10L, 99L, "Motif")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---- Annulation ----

    @Test
    void annuler_ok() {
        RendezVous rv = new RendezVous();
        rv.setId(1L);
        rv.setStatut(StatutRendezVous.EN_ATTENTE);
        rv.setDisponibilite(disponibilite);

        when(rendezVousRepo.findById(1L)).thenReturn(Optional.of(rv));
        when(rendezVousRepo.save(rv)).thenReturn(rv);
        when(mapper.toRendezVousResponse(rv)).thenReturn(
                new RendezVousResponse(1L, 1L, 10L, null, null, "Empêchement", StatutRendezVous.ANNULE, null));

        RendezVousResponse resp = service.annulerRendezVous(1L, new AnnulationRequest("Empêchement"));
        assertThat(resp.statut()).isEqualTo(StatutRendezVous.ANNULE);
        assertThat(disponibilite.isLibre()).isTrue(); // créneau re-libéré

        // Async event must have been scheduled
        verify(rdvEventPublisher).publierRdvAnnule(any());
    }

    @Test
    void confirmer_ok() {
        RendezVous rv = new RendezVous();
        rv.setId(1L);
        rv.setStatut(StatutRendezVous.EN_ATTENTE);

        when(rendezVousRepo.findById(1L)).thenReturn(Optional.of(rv));
        when(rendezVousRepo.save(rv)).thenReturn(rv);
        when(mapper.toRendezVousResponse(rv)).thenReturn(
                new RendezVousResponse(1L, 1L, 10L, null, null, null, StatutRendezVous.CONFIRME, null));

        RendezVousResponse resp = service.confirmerRendezVous(1L);
        assertThat(resp.statut()).isEqualTo(StatutRendezVous.CONFIRME);
    }
}
