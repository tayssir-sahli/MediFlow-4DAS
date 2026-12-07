package com.mediflow.pharmacie.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Delivrance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long pharmacieId;

    @Column(nullable = false, unique = true)
    private String ordonnanceCode;

    @Column(nullable = false)
    private LocalDateTime dateDelivrance = LocalDateTime.now();

    @ElementCollection
    @CollectionTable(name = "delivrance_ligne", joinColumns = @JoinColumn(name = "delivrance_id"))
    private List<LigneDelivrance> lignes = new ArrayList<>();
}
