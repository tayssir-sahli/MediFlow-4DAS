package com.mediflow.notification.repository;

import com.mediflow.notification.model.Notification;
import com.mediflow.notification.model.enums.TypeNotification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByUserIdOrderByDateEnvoiDesc(Long userId);

    List<Notification> findByUserIdAndLueFalse(Long userId);

    long countByUserIdAndLueFalse(Long userId);
    boolean existsByTypeAndReference(TypeNotification type, String reference);
}
