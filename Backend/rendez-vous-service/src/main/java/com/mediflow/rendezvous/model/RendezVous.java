package com.mediflow.rendezvous.model;

import com.mediflow.rendezvous.model.enums.StatutRendezVous;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "rendez_vous")
@Getter @Setter @NoArgsConstructor
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "medecin_id", nullable = false)
    private Long medecinId;

    /** Horodatage exact du rendez-vous (date + heure de début du créneau). */
    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false, length = 500)
    private String motif;

    @Column(name = "motif_annulation", length = 500)
    private String motifAnnulation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRendezVous statut = StatutRendezVous.EN_ATTENTE;

    /** Lien vers le créneau réservé (nullable : créneau supprimé après coup). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disponibilite_id")
    private Disponibilite disponibilite;
}
