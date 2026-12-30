package com.mediflow.notification.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediflow.notification.dto.response.PublicationResponse;
import com.mediflow.notification.event.Topics;
import com.mediflow.notification.exception.ServiceIndisponibleException;
import com.mediflow.notification.service.PublicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicationServiceImpl implements PublicationService {

    private static final long DELAI_SECONDES = 10;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public PublicationResponse publier(String topic, Map<String, Object> evenement) {
        if (!Topics.TOUS.contains(topic)) {
            throw new IllegalArgumentException("Topic inconnu : '" + topic + "'. Topics acceptés : " + Topics.TOUS);
        }
        String json = enJson(evenement);
        try {
            RecordMetadata meta = kafkaTemplate.send(topic, json).get(DELAI_SECONDES, TimeUnit.SECONDS)
                    .getRecordMetadata();
            log.info("Événement publié sur {} (partition {}, offset {})", topic, meta.partition(), meta.offset());
            return new PublicationResponse(topic, meta.partition(), meta.offset(), json);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceIndisponibleException("Publication interrompue", e);
        } catch (ExecutionException | TimeoutException | KafkaException e) {
            throw new ServiceIndisponibleException("Kafka est indisponible (localhost:9092 est-il lancé ?)", e);
        }
    }

    private String enJson(Map<String, Object> evenement) {
        try {
            return objectMapper.writeValueAsString(evenement);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Événement impossible à convertir en JSON", e);
        }
    }
}
