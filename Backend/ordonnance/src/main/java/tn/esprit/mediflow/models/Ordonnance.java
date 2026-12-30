package tn.esprit.mediflow.models;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordonnance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ordonnance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrdonnance;


    private String code;

    private Long patientId;

    private Long medecinId;

    private LocalDate dateEmission;

    private LocalDate dateExpiration;

    @Enumerated(EnumType.STRING)
    private StatutOrdonnance statut;

    private LocalDateTime createdAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "ordonnance",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<LigneOrdonnance> lignes;
}