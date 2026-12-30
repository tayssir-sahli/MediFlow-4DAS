package com.mediflow.notification.service;

import com.mediflow.notification.dto.response.EvenementTraiteResponse;

import java.util.List;

/** Consultation des événements Kafka déjà traités (journal de l'idempotence). */
public interface EvenementTraiteService {

    /** Du plus récent au plus ancien. */
    List<EvenementTraiteResponse> getEvenementsTraites();
}
