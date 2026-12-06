package com.mediflow.notification.service.impl;

import com.mediflow.notification.mapper.NotificationMapper;
import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.Notification;
import com.mediflow.notification.model.enums.Canal;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.repository.DestinataireRepository;
import com.mediflow.notification.repository.NotificationRepository;
import com.mediflow.notification.service.EmailService;
import com.mediflow.notification.service.EnvoiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnvoiServiceImpl implements EnvoiService {

    static final String TOPIC_UTILISATEUR = "/topic/notifications/";

    private final NotificationRepository repository;
    private final DestinataireRepository destinataireRepository;
    private final NotificationMapper mapper;
    private final SimpMessagingTemplate websocket;
    private final EmailService emailService;

    @Override
    public void notifier(Long userId, TypeNotification type, String titre, String message) {
        // 1. Notification dans l'application : enregistrée puis poussée en temps réel
        Notification notification = repository.save(Notification.builder()
                .userId(userId).type(type).titre(titre).message(message)
                .canal(Canal.APP).lue(false)
                .build());
        websocket.convertAndSend(TOPIC_UTILISATEUR + userId, mapper.toResponse(notification));

        // 2. Email, si l'adresse est connue (reçue avec user.registered)
        destinataireRepository.findById(userId)
                .map(Destinataire::getEmail)
                .filter(email -> emailService.envoyer(email, titre, message))
                .ifPresent(email -> repository.save(Notification.builder()
                        .userId(userId).type(type).titre(titre).message(message)
                        .canal(Canal.EMAIL).lue(true)
                        .build()));

        log.info("Notification {} envoyée à l'utilisateur {}", type, userId);
    }
}
