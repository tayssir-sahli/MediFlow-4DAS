package com.mediflow.billing_service.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Component
public class BillingEventPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public BillingEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    // Envoie le message seulement après l'enregistrement en base
    @TransactionalEventListener
    public void publier(BillingEvent event) {
        kafka.send(event.topic(),
                String.valueOf(event.payload().factureId()),
                mapper.writeValueAsString(event.payload()));
    }
}