package com.mediflow.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediflow.notification.event.OrdonnanceEmiseEvent;
import com.mediflow.notification.event.RdvEvent;
import com.mediflow.notification.service.EvenementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class EvenementListenerTest {

    @Mock
    private EvenementService service;

    private EvenementListener listener;

    @BeforeEach
    void setUp() {
        listener = new EvenementListener(service, new ObjectMapper().findAndRegisterModules());
    }

    @Test
    void litLeJsonDeRdvCree_etLeTransmetAuService() {
        listener.onRdvCree("""
                { "rdvId": 42, "patientId": 12, "medecinId": 5, "dateHeure": "2026-12-03T10:30:00" }
                """);

        verify(service).traiterRdvCree(
                new RdvEvent(42L, 12L, 5L, LocalDateTime.of(2026, 12, 3, 10, 30), null, null));
    }

    @Test
    void litLeJsonDOrdonnanceEmise() {
        listener.onOrdonnanceEmise("""
                { "ordonnanceId": 101, "code": "ORD-7F3K", "patientId": 12, "medecinId": 5 }
                """);

        verify(service).traiterOrdonnanceEmise(new OrdonnanceEmiseEvent(101L, "ORD-7F3K", 12L, 5L));
    }

    @Test
    void ignoreUnMessageIllisible() {
        listener.onRdvCree("ceci n'est pas du JSON");

        verifyNoInteractions(service);
    }
}
