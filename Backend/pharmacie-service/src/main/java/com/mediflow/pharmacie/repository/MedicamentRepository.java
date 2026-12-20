package com.mediflow.pharmacie.repository;

import com.mediflow.pharmacie.model.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicamentRepository extends JpaRepository<Medicament, Long> {
    boolean existsByNomIgnoreCase(String nom);

    Optional<Medicament> findByNomIgnoreCase(String nom);
}