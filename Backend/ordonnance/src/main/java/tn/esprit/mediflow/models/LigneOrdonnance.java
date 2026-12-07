
package tn.esprit.mediflow.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import tn.esprit.mediflow.models.Ordonnance;

@Entity
@Table(name = "ligne_ordonnance")
@Getter
@Setter
public class LigneOrdonnance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLigneOrdonnance;

    private Long medicamentId;

    @Column(nullable = false, length = 150)
    private String medicamentNom;

    @Column(nullable = false)
    private int quantite;

    @Column(nullable = false, length = 255)
    private String posologie;

    @Column(nullable = false)
    private int duree;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordonnance_id", nullable = false)
    private Ordonnance ordonnance;
}
