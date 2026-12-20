package com.mediflow.notification.service;

import com.mediflow.notification.dto.response.CompteurResponse;
import com.mediflow.notification.dto.response.MiseAJourResponse;
import com.mediflow.notification.dto.response.NotificationResponse;
import com.mediflow.notification.model.Notification;

import java.util.List;

/** Consultation et gestion des notifications par le front-end (API REST). */
public interface NotificationService {

    /** Notifications de l'application (canal APP) d'un utilisateur, de la plus récente à la plus ancienne. */
    List<NotificationResponse> getNotifications(Long userId);

    /** Nombre de notifications non lues : le chiffre affiché sur la cloche. */
    CompteurResponse compterNonLues(Long userId);

    /** Marque une notification comme lue. Lève ResourceNotFoundException si elle n'existe pas. */
    NotificationResponse marquerCommeLue(String notificationId);

    /** Marque toutes les notifications non lues d'un utilisateur comme lues. */
    MiseAJourResponse marquerToutesCommeLues(Long userId);

    /** Supprime une notification. Lève ResourceNotFoundException si elle n'existe pas. */
    void supprimer(String notificationId);
}
