package com.mediflow.pharmacie.model;

import com.mediflow.pharmacie.model.enums.NiveauStock;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Stock d'un medicament dans une pharmacie. pharmacieId vient du service Utilisateurs (pas de lien direct). */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"pharmacie_id", "medicament_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pharmacie_id", nullable = false)
    private Long pharmacieId;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "medicament_id")
    private Medicament medicament;

    @Column(nullable = false)
    private int quantite;

    @Column(nullable = false)
    private int seuilAlerte = 10;

    public NiveauStock niveau() {
        if (quantite <= 0) return NiveauStock.RUPTURE;
        if (quantite <= seuilAlerte) return NiveauStock.FAIBLE;
        return NiveauStock.NORMAL;
    }
}
