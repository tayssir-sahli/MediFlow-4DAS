package com.mediflow.notification.service.impl;

import com.mediflow.notification.dto.response.CompteurResponse;
import com.mediflow.notification.dto.response.MiseAJourResponse;
import com.mediflow.notification.dto.response.NotificationResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.mapper.NotificationMapper;
import com.mediflow.notification.model.Notification;
import com.mediflow.notification.model.enums.Canal;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.repository.NotificationRepository;
import com.mediflow.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;
    private final NotificationMapper mapper;

    @Override
    public List<NotificationResponse> getNotifications(Long userId) {
        List<Notification> notifications = repository.findByUserIdOrderByDateEnvoiDesc(userId).stream()
                .filter(notification -> notification.getCanal() == Canal.APP)
                .toList();
        return mapper.toResponses(notifications);
    }

    @Override
    public CompteurResponse compterNonLues(Long userId) {
        return new CompteurResponse(repository.countByUserIdAndLueFalse(userId));
    }

    @Override
    public NotificationResponse marquerCommeLue(String notificationId) {
        Notification notification = trouver(notificationId);
        if (!notification.isLue()) {
            notification.setLue(true);
            notification = repository.save(notification);
        }
        return mapper.toResponse(notification);
    }

    @Override
    public MiseAJourResponse marquerToutesCommeLues(Long userId) {
        List<Notification> nonLues = repository.findByUserIdAndLueFalse(userId);
        nonLues.forEach(notification -> notification.setLue(true));
        repository.saveAll(nonLues);
        return new MiseAJourResponse(nonLues.size());
    }

    @Override
    public void supprimer(String notificationId) {
        repository.delete(trouver(notificationId));
        log.info("Notification {} supprimée", notificationId);
    }

    private Notification trouver(String notificationId) {
        return repository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable : " + notificationId));
    }


}
