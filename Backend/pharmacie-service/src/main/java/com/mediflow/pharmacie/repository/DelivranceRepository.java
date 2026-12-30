package com.mediflow.pharmacie.repository;

import com.mediflow.pharmacie.model.Delivrance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DelivranceRepository extends JpaRepository<Delivrance, Long> {
    boolean existsByOrdonnanceCode(String ordonnanceCode);
}
