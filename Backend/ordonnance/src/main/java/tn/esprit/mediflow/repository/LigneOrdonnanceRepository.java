
package tn.esprit.mediflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.mediflow.models.LigneOrdonnance;

import java.util.List;

public interface LigneOrdonnanceRepository
        extends JpaRepository<LigneOrdonnance, Long> {

    List<LigneOrdonnance> findByOrdonnance_IdOrdonnance(Long ordonnanceId);
}
