package com.mediflow.notification.service;

import com.mediflow.notification.model.enums.TypeNotification;

/** Crée une notification et la transmet à l'utilisateur (temps réel et email). */
public interface EnvoiService {

    /**
     * Enregistre une notification APP, la pousse en temps réel par WebSocket,
     * puis envoie un email si l'adresse de l'utilisateur est connue.
     */
    void notifier(Long userId, TypeNotification type, String titre, String message);
}
