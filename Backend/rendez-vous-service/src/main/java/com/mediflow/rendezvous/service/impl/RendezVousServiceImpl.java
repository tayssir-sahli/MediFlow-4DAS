package com.mediflow.rendezvous.service.impl;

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

    @Override
    @Transactional
    public RendezVousResponse reserverRendezVous(RendezVousRequest request) {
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

        log.info("[rendez-vous.reserve] patient={} medecin={} creneau={}",
                request.patientId(), request.medecinId(), dispo.getId());
        return mapper.toRendezVousResponse(rendezVousRepo.save(rv));
    }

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

        log.info("[rendez-vous.annule] id={} motif={}", rendezVousId, request.motifAnnulation());
        return mapper.toRendezVousResponse(rendezVousRepo.save(rv));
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

    //asynchone avec dossier medical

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
                rdv.getPatientId(),        // à adapter aux noms de son entité
                rdv.getMedecinId(),
                rdv.getDateHeure(),        // la date et l'heure du rendez-vous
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
