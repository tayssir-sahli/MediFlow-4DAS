
package tn.esprit.mediflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.mediflow.models.Ordonnance;

import java.util.Optional;

public interface OrdonnanceRepository
        extends JpaRepository<Ordonnance, Long> {

    Optional<Ordonnance> findByCode(String code);
}
