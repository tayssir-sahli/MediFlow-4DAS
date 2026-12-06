package com.mediflow.notification.repository;

import com.mediflow.notification.model.Statistique;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StatistiqueRepository extends MongoRepository<Statistique, String> {

    List<Statistique> findByCleOrderByTypeAscPeriodeDesc(String cle);
}
