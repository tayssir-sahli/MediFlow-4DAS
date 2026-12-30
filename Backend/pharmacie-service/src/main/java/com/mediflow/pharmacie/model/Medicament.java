package com.mediflow.pharmacie.model;

import com.mediflow.pharmacie.model.enums.FormeMedicament;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Medicament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    private String dosage;

    @Enumerated(EnumType.STRING)
    private FormeMedicament forme;

    @Column(length = 1000)
    private String description;
}
