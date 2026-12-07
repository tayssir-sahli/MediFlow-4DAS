package com.mediflow.notification.service;

import com.mediflow.notification.dto.request.DestinataireRequest;
import com.mediflow.notification.dto.response.DestinataireResponse;
import com.mediflow.notification.model.enums.Role;

import java.util.List;

/** Destinataires des notifications : copie locale de l'email, du nom et du rôle des utilisateurs. */
public interface DestinataireService {

    /** Tous les destinataires, ou seulement ceux d'un rôle si {@code role} n'est pas null. */
    List<DestinataireResponse> getDestinataires(Role role);

    /** Lève ResourceNotFoundException si le destinataire n'existe pas. */
    DestinataireResponse getDestinataire(Long userId);

    /** Crée le destinataire ou met à jour ses coordonnées. */
    DestinataireResponse enregistrer(Long userId, DestinataireRequest request);

    /** Lève ResourceNotFoundException si le destinataire n'existe pas. */
    void supprimer(Long userId);
}
