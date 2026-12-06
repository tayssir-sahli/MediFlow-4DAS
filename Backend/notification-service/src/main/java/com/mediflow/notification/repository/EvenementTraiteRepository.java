package com.mediflow.notification.repository;

import com.mediflow.notification.model.EvenementTraite;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EvenementTraiteRepository extends MongoRepository<EvenementTraite, String> {
}
