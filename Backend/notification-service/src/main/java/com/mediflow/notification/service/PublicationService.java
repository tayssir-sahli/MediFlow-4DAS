package com.mediflow.notification.service;

import com.mediflow.notification.dto.response.PublicationResponse;

import java.util.Map;

/**
 * Publie un événement sur un topic Kafka, exactement comme le ferait un autre microservice.
 * Sert à la démonstration (Swagger) et à tester le service sans attendre les autres équipes.
 */
public interface PublicationService {

    /**
     * Lève IllegalArgumentException si le topic n'est pas écouté par le service,
     * ServiceIndisponibleException si Kafka ne répond pas.
     */
    PublicationResponse publier(String topic, Map<String, Object> evenement);
}
