package com.mediflow.rendezvous.repository;

import com.mediflow.rendezvous.model.Disponibilite;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DisponibiliteRepository extends JpaRepository<Disponibilite, Long> {

    /** Tous les créneaux d'un médecin (agenda complet). */
    List<Disponibilite> findByMedecinIdOrderByDateAscHeureDebutAsc(Long medecinId);

    /** Créneaux libres d'un médecin à partir d'aujourd'hui. */
    List<Disponibilite> findByMedecinIdAndLibreAndDateGreaterThanEqualOrderByDateAscHeureDebutAsc(
            Long medecinId, boolean libre, LocalDate fromDate);

    /** Vérifie l'unicité d'un créneau avant création. */
    boolean existsByMedecinIdAndDateAndHeureDebut(Long medecinId,
                                                  java.time.LocalDate date,
                                                  java.time.LocalTime heureDebut);

    /** Lecture avec verrou pour éviter la double réservation. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Disponibilite d WHERE d.id = :id")
    Optional<Disponibilite> findByIdForUpdate(@Param("id") Long id);
}
