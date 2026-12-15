package com.mediflow.pharmacie.repository;

import com.mediflow.pharmacie.model.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicamentRepository extends JpaRepository<Medicament, Long> {
    boolean existsByNomIgnoreCase(String nom);
}
