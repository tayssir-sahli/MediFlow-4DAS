package com.mediflow.rendezvous.service;

import com.mediflow.rendezvous.dto.TerminerConsultationRequest;
import com.mediflow.rendezvous.dto.request.AnnulationRequest;
import com.mediflow.rendezvous.dto.request.DisponibiliteRequest;
import com.mediflow.rendezvous.dto.request.RendezVousRequest;
import com.mediflow.rendezvous.dto.response.DisponibiliteResponse;
import com.mediflow.rendezvous.dto.response.RendezVousResponse;

import java.util.List;

public interface RendezVousService {

    // --- Disponibilités ---

    /** Le médecin définit un créneau de consultation. */
    DisponibiliteResponse ajouterDisponibilite(Long medecinId, DisponibiliteRequest request);

    /** Supprime un créneau libre (interdit s'il est déjà réservé). */
    void supprimerDisponibilite(Long medecinId, Long disponibiliteId);

    /** Agenda complet d'un médecin (tous créneaux). */
    List<DisponibiliteResponse> agendaMedecin(Long medecinId);

    /** Créneaux libres d'un médecin (pour la réservation). */
    List<DisponibiliteResponse> creneauxLibres(Long medecinId);

    // --- Rendez-Vous ---

    /** Réserve un créneau libre pour un patient. */
    RendezVousResponse reserverRendezVous(RendezVousRequest request);

    /** Annule un rendez-vous avec motif (patient ou médecin). */
    RendezVousResponse annulerRendezVous(Long rendezVousId, AnnulationRequest request);

    /** Marque un rendez-vous comme terminé (médecin). */
    RendezVousResponse terminerRendezVous(Long rendezVousId);

    /** Confirme un rendez-vous en attente (médecin). */
    RendezVousResponse confirmerRendezVous(Long rendezVousId);

    /** Agenda complet d'un patient. */
    List<RendezVousResponse> agendaPatient(Long patientId);

    /** Agenda complet d'un médecin (côté rendez-vous). */
    List<RendezVousResponse> rendezVousMedecin(Long medecinId);

    /** Détail d'un rendez-vous. */
    RendezVousResponse obtenirRendezVous(Long rendezVousId);

    public RendezVousResponse terminer(Long rendezVousId, TerminerConsultationRequest request);
}
