package com.mediflow.rendezvous.service.impl;

import com.mediflow.rendezvous.client.UserDto;
import com.mediflow.rendezvous.client.UserServiceClient;
import com.mediflow.rendezvous.dto.TerminerConsultationRequest;
import com.mediflow.rendezvous.dto.request.AnnulationRequest;
import com.mediflow.rendezvous.dto.request.DisponibiliteRequest;
import com.mediflow.rendezvous.dto.request.RendezVousRequest;
import com.mediflow.rendezvous.dto.response.DisponibiliteResponse;
import com.mediflow.rendezvous.dto.response.RendezVousResponse;
import com.mediflow.rendezvous.exception.ConflictException;
import com.mediflow.rendezvous.exception.ResourceNotFoundException;
import com.mediflow.rendezvous.mapper.RendezVousMapper;
import com.mediflow.rendezvous.messaging.ConsultationEventPublisher;
import com.mediflow.rendezvous.messaging.ConsultationTermineeEvent;
import com.mediflow.rendezvous.messaging.RdvAnnuleEvent;
import com.mediflow.rendezvous.messaging.RdvCreeEvent;
import com.mediflow.rendezvous.messaging.RdvEventPublisher;
import com.mediflow.rendezvous.model.Disponibilite;
import com.mediflow.rendezvous.model.RendezVous;
import com.mediflow.rendezvous.model.enums.StatutRendezVous;
import com.mediflow.rendezvous.repository.DisponibiliteRepository;
import com.mediflow.rendezvous.repository.RendezVousRepository;
import com.mediflow.rendezvous.service.RendezVousService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RendezVousServiceImpl implements RendezVousService {

    private static final Logger log = LoggerFactory.getLogger(RendezVousServiceImpl.class);

    private final DisponibiliteRepository disponibiliteRepo;
    private final RendezVousRepository rendezVousRepo;
    private final RendezVousMapper mapper;
    private final ConsultationEventPublisher eventPublisher;

    // --- communication synchrone (REST / OpenFeign) ---
    private final UserServiceClient userServiceClient;

    // --- communication asynchrone (Kafka) ---
    private final RdvEventPublisher rdvEventPublisher;


    // =========================================================
    //  DISPONIBILITES
    // =========================================================

    @Override
    @Transactional
    public DisponibiliteResponse ajouterDisponibilite(Long medecinId, DisponibiliteRequest request) {
        if (request.heureFin().isBefore(request.heureDebut()) || request.heureFin().equals(request.heureDebut())) {
            throw new ConflictException("L'heure de fin doit être après l'heure de début.");
        }
        if (disponibiliteRepo.existsByMedecinIdAndDateAndHeureDebut(medecinId, request.date(), request.heureDebut())) {
            throw new ConflictException("Un créneau existe déjà pour ce médecin à cette date et cette heure.");
        }
        Disponibilite dispo = mapper.toDisponibilite(request);
        dispo.setMedecinId(medecinId);
        return mapper.toDisponibiliteResponse(disponibiliteRepo.save(dispo));
    }

    @Override
    @Transactional
    public void supprimerDisponibilite(Long medecinId, Long disponibiliteId) {
        Disponibilite dispo = getDisponibiliteOuException(disponibiliteId);
        if (!dispo.getMedecinId().equals(medecinId)) {
            throw new ConflictException("Ce créneau n'appartient pas à ce médecin.");
        }
        if (!dispo.isLibre()) {
            throw new ConflictException("Impossible de supprimer un créneau déjà réservé.");
        }
        disponibiliteRepo.delete(dispo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisponibiliteResponse> agendaMedecin(Long medecinId) {
        return disponibiliteRepo
                .findByMedecinIdOrderByDateAscHeureDebutAsc(medecinId)
                .stream().map(mapper::toDisponibiliteResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisponibiliteResponse> creneauxLibres(Long medecinId) {
        return disponibiliteRepo
                .findByMedecinIdAndLibreAndDateGreaterThanEqualOrderByDateAscHeureDebutAsc(
                        medecinId, true, LocalDate.now())
                .stream().map(mapper::toDisponibiliteResponse).toList();
    }

    // =========================================================
    //  RENDEZ-VOUS
    // =========================================================

    /**
     * Réserve un créneau pour un patient.
     *
     * <p><b>Communication synchrone :</b> avant d'enregistrer le rendez-vous,
     * le service appelle user-service via OpenFeign ({@link UserServiceClient}) pour
     * vérifier que le patient et le médecin existent et sont actifs.
     * Si user-service ne répond pas, le fallback lève une
     * {@link com.mediflow.rendezvous.exception.ServiceIndisponibleException} (HTTP 503).</p>
     *
     * <p><b>Communication asynchrone :</b> après le commit de la transaction,
     * un événement {@code rdv.cree} est publié sur Kafka.
     * notification-service le consomme pour envoyer une confirmation au patient et au médecin.</p>
     */
    @Override
    @Transactional
    public RendezVousResponse reserverRendezVous(RendezVousRequest request) {

        // ---- Communication SYNCHRONE : validation patient + médecin ----
        UserDto patient = userServiceClient.getUtilisateur(request.patientId());
        if (patient == null || !patient.actif()) {
            throw new ConflictException("Patient introuvable ou inactif : " + request.patientId());
        }

        UserDto medecin = userServiceClient.getUtilisateur(request.medecinId());
        if (medecin == null || !medecin.actif()) {
            throw new ConflictException("Médecin introuvable ou inactif : " + request.medecinId());
        }
        // ----------------------------------------------------------------

        // Verrou pessimiste pour éviter la double réservation
        Disponibilite dispo = disponibiliteRepo.findByIdForUpdate(request.disponibiliteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Créneau introuvable : " + request.disponibiliteId()));

        if (!dispo.getMedecinId().equals(request.medecinId())) {
            throw new ConflictException("Ce créneau n'appartient pas au médecin " + request.medecinId());
        }
        if (!dispo.isLibre()) {
            throw new ConflictException("Ce créneau n'est plus disponible.");
        }
        if (dispo.getDate().isBefore(LocalDate.now().minusDays(1))) {
            throw new ConflictException("Ce créneau est passé.");
        }

        dispo.setLibre(false);
        disponibiliteRepo.save(dispo);

        RendezVous rv = new RendezVous();
        rv.setPatientId(request.patientId());
        rv.setMedecinId(request.medecinId());
        rv.setDateHeure(dispo.getDate().atTime(dispo.getHeureDebut()));
        rv.setMotif(request.motif());
        rv.setStatut(StatutRendezVous.EN_ATTENTE);
        rv.setDisponibilite(dispo);

        RendezVous saved = rendezVousRepo.save(rv);
        log.info("[rendez-vous.reserve] patient={} medecin={} creneau={}",
                request.patientId(), request.medecinId(), dispo.getId());

        // ---- Communication ASYNCHRONE : notifier notification-service ----
        rdvEventPublisher.publierRdvCree(new RdvCreeEvent(
                saved.getId(),
                saved.getPatientId(),
                saved.getMedecinId(),
                saved.getDateHeure(),
                null,   // annulePar : non pertinent ici
                null    // motif annulation : non pertinent ici
        ));
        // ------------------------------------------------------------------

        return mapper.toRendezVousResponse(saved);
    }

    /**
     * Annule un rendez-vous.
     *
     * <p>Après le commit, un événement {@code rdv.annule} est publié sur Kafka.
     * notification-service prévient l'autre partie (patient ou médecin).</p>
     */
    @Override
    @Transactional
    public RendezVousResponse annulerRendezVous(Long rendezVousId, AnnulationRequest request) {
        RendezVous rv = getRendezVousOuException(rendezVousId);

        if (rv.getStatut() == StatutRendezVous.ANNULE) {
            throw new ConflictException("Ce rendez-vous est déjà annulé.");
        }
        if (rv.getStatut() == StatutRendezVous.TERMINE) {
            throw new ConflictException("Un rendez-vous terminé ne peut pas être annulé.");
        }

        rv.setStatut(StatutRendezVous.ANNULE);
        rv.setMotifAnnulation(request.motifAnnulation());

        // Libérer le créneau pour qu'il soit de nouveau réservable
        if (rv.getDisponibilite() != null) {
            Disponibilite dispo = rv.getDisponibilite();
            dispo.setLibre(true);
            disponibiliteRepo.save(dispo);
        }

        RendezVous saved = rendezVousRepo.save(rv);
        log.info("[rendez-vous.annule] id={} motif={}", rendezVousId, request.motifAnnulation());

        // ---- Communication ASYNCHRONE : notifier notification-service ----
        rdvEventPublisher.publierRdvAnnule(new RdvAnnuleEvent(
                saved.getId(),
                saved.getPatientId(),
                saved.getMedecinId(),
                saved.getDateHeure(),
                null,                           // annulePar : à enrichir quand le JWT est propagé
                request.motifAnnulation()
        ));
        // ------------------------------------------------------------------

        return mapper.toRendezVousResponse(saved);
    }

    @Override
    @Transactional
    public RendezVousResponse confirmerRendezVous(Long rendezVousId) {
        RendezVous rv = getRendezVousOuException(rendezVousId);
        if (rv.getStatut() != StatutRendezVous.EN_ATTENTE) {
            throw new ConflictException("Seul un rendez-vous EN_ATTENTE peut être confirmé. Statut actuel : " + rv.getStatut());
        }
        rv.setStatut(StatutRendezVous.CONFIRME);
        log.info("[rendez-vous.confirme] id={}", rendezVousId);
        return mapper.toRendezVousResponse(rendezVousRepo.save(rv));
    }

    @Override
    @Transactional
    public RendezVousResponse terminerRendezVous(Long rendezVousId) {
        RendezVous rv = getRendezVousOuException(rendezVousId);
        if (rv.getStatut() == StatutRendezVous.ANNULE) {
            throw new ConflictException("Un rendez-vous annulé ne peut pas être marqué comme terminé.");
        }
        if (rv.getStatut() == StatutRendezVous.TERMINE) {
            throw new ConflictException("Ce rendez-vous est déjà terminé.");
        }
        rv.setStatut(StatutRendezVous.TERMINE);
        log.info("[rendez-vous.termine] id={}", rendezVousId);
        return mapper.toRendezVousResponse(rendezVousRepo.save(rv));
    }

    /** Communication asynchrone avec dossier-médical via consultation.terminee. */
    @Override
    @Transactional
    public RendezVousResponse terminer(Long rendezVousId, TerminerConsultationRequest request) {
        RendezVous rdv = getRendezVousOuException(rendezVousId);
        if (rdv.getStatut() == StatutRendezVous.ANNULE) {
            throw new ConflictException("Un rendez-vous annulé ne peut pas être marqué comme terminé.");
        }
        if (rdv.getStatut() == StatutRendezVous.TERMINE) {
            throw new ConflictException("Ce rendez-vous est déjà terminé.");
        }
        rdv.setStatut(StatutRendezVous.TERMINE);
        log.info("[rendez-vous.termine] id={}", rendezVousId);
        eventPublisher.publier(new ConsultationTermineeEvent(
                rdv.getId(),
                rdv.getPatientId(),
                rdv.getMedecinId(),
                rdv.getDateHeure(),
                request.diagnostic(),
                request.compteRendu()));
        return mapper.toRendezVousResponse(rendezVousRepo.save(rdv));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RendezVousResponse> agendaPatient(Long patientId) {
        return rendezVousRepo
                .findByPatientIdOrderByDateHeureAsc(patientId)
                .stream().map(mapper::toRendezVousResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RendezVousResponse> rendezVousMedecin(Long medecinId) {
        return rendezVousRepo
                .findByMedecinIdOrderByDateHeureAsc(medecinId)
                .stream().map(mapper::toRendezVousResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RendezVousResponse obtenirRendezVous(Long rendezVousId) {
        return mapper.toRendezVousResponse(getRendezVousOuException(rendezVousId));
    }

    // =========================================================
    //  HELPERS
    // =========================================================

    private RendezVous getRendezVousOuException(Long id) {
        return rendezVousRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rendez-vous introuvable : " + id));
    }

    private Disponibilite getDisponibiliteOuException(Long id) {
        return disponibiliteRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Créneau introuvable : " + id));
    }
}
