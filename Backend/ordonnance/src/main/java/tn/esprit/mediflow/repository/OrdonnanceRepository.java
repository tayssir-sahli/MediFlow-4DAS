
package tn.esprit.mediflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.mediflow.models.Ordonnance;

public interface OrdonnanceRepository
        extends JpaRepository<Ordonnance, Long> {
}
