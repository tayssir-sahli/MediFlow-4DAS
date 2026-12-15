package com.mediflow.pharmacie.repository;

import com.mediflow.pharmacie.model.Stock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByPharmacieId(Long pharmacieId);

    Optional<Stock> findByPharmacieIdAndMedicamentId(Long pharmacieId, Long medicamentId);

    /** Verrou pessimiste : evite que deux delivrances simultanees depassent le stock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.pharmacieId = :pid and s.medicament.id = :mid")
    Optional<Stock> findForUpdate(@Param("pid") Long pharmacieId, @Param("mid") Long medicamentId);
}
