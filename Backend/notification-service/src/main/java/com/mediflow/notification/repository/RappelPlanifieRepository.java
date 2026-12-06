package com.mediflow.notification.repository;

import com.mediflow.notification.model.RappelPlanifie;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RappelPlanifieRepository extends MongoRepository<RappelPlanifie, String> {

    boolean existsByRdvId(Long rdvId);

    List<RappelPlanifie> findByEnvoyeOrderByDateHeureAsc(boolean envoye);

    long deleteByRdvId(Long rdvId);

    /** Rappels pas encore envoyés dont le rendez-vous tombe dans l'intervalle [debut, fin[. */
    List<RappelPlanifie> findByEnvoyeFalseAndDateHeureGreaterThanEqualAndDateHeureLessThan(
            LocalDateTime debut, LocalDateTime fin);
}
