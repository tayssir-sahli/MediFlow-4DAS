package com.mediflow.notification.repository;

import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.enums.Role;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DestinataireRepository extends MongoRepository<Destinataire, Long> {

    List<Destinataire> findByRole(Role role);
}
