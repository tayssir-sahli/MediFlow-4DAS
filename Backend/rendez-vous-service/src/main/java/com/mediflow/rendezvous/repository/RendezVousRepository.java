package com.mediflow.rendezvous.repository;

import com.mediflow.rendezvous.model.RendezVous;
import com.mediflow.rendezvous.model.enums.StatutRendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    /** Agenda du patient (tous statuts). */
    List<RendezVous> findByPatientIdOrderByDateHeureAsc(Long patientId);

    /** Agenda du médecin (tous statuts). */
    List<RendezVous> findByMedecinIdOrderByDateHeureAsc(Long medecinId);

    /** Agenda du patient filtré par statut. */
    List<RendezVous> findByPatientIdAndStatutOrderByDateHeureAsc(Long patientId, StatutRendezVous statut);

    /** Agenda du médecin filtré par statut. */
    List<RendezVous> findByMedecinIdAndStatutOrderByDateHeureAsc(Long medecinId, StatutRendezVous statut);
}
