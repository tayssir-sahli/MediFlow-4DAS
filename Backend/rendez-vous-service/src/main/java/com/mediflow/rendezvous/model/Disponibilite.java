package com.mediflow.rendezvous.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Créneau de consultation défini par un médecin.
 * Un créneau peut être reservé par au plus un rendez-vous (libre = false).
 */
@Entity
@Table(name = "disponibilite",
       uniqueConstraints = @UniqueConstraint(columnNames = {"medecin_id", "date", "heure_debut"}))
@Getter @Setter @NoArgsConstructor
public class Disponibilite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medecin_id", nullable = false)
    private Long medecinId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;

    /** true = créneau disponible, false = déjà réservé. */
    @Column(nullable = false)
    private boolean libre = true;
}
