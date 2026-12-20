package com.mediflow.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediflow.notification.dto.response.PublicationResponse;
import com.mediflow.notification.exception.ServiceIndisponibleException;
import com.mediflow.notification.service.impl.PublicationServiceImpl;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicationServiceImplTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    private PublicationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PublicationServiceImpl(kafkaTemplate, new ObjectMapper());
    }

    @Test
    void publier_envoieLeJsonSurLeTopic() {
        String json = "{\"rdvId\":42}";
        RecordMetadata meta = new RecordMetadata(new TopicPartition("rdv.cree", 0), 17, 0, 0L, 0, 0);
        when(kafkaTemplate.send("rdv.cree", json)).thenReturn(CompletableFuture.completedFuture(
                new SendResult<>(new ProducerRecord<>("rdv.cree", json), meta)));

        PublicationResponse resultat = service.publier("rdv.cree", Map.of("rdvId", 42));

        assertEquals("rdv.cree", resultat.topic());
        assertEquals(17, resultat.offset());
        assertEquals(json, resultat.message());
    }

    @Test
    void publier_topicInconnu_leveIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.publier("inconnu", Map.of()));
        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void publier_kafkaEnPanne_leveServiceIndisponible() {
        when(kafkaTemplate.send(anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker absent")));

        assertThrows(ServiceIndisponibleException.class,
                () -> service.publier("rdv.cree", Map.of("rdvId", 42)));
    }

    @Test
    void publier_brokerInjoignable_leveServiceIndisponible() {
        when(kafkaTemplate.send(anyString(), anyString()))
                .thenThrow(new org.springframework.kafka.KafkaException("Send failed"));

        assertThrows(ServiceIndisponibleException.class,
                () -> service.publier("rdv.cree", Map.of("rdvId", 42)));
    }
}
