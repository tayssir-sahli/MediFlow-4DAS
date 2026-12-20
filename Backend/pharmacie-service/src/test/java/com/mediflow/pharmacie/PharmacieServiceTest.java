package com.mediflow.pharmacie;

import com.mediflow.pharmacie.client.OrdonnanceClient;
import com.mediflow.pharmacie.client.dto.LigneOrdonnanceDto;
import com.mediflow.pharmacie.client.dto.OrdonnanceDto;
import com.mediflow.pharmacie.dto.request.DelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.request.StockUpdateRequest;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.exception.ConflictException;
import com.mediflow.pharmacie.model.enums.FormeMedicament;
import com.mediflow.pharmacie.service.PharmacieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.TestPropertySource;


import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false"
})
class PharmacieServiceTest {

    @Autowired
    PharmacieService service;

    @MockBean
    OrdonnanceClient ordonnanceClient;

    @MockBean
    KafkaTemplate<String, String> kafkaTemplate;

    @BeforeEach
    void preparerKafka() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));
    }

    private OrdonnanceDto ordonnance(String code, String statut, Long medicamentId, String nom, int quantite) {
        return new OrdonnanceDto(10L, code, 1L, 2L, LocalDate.now(), LocalDate.now().plusDays(30), statut,
                List.of(new LigneOrdonnanceDto(medicamentId, nom, quantite)));
    }

    @Test
    void delivranceDecrementeLeStockEtPublieUnEvenement() {
        MedicamentResponse m = service.creerMedicament(
                new MedicamentRequest("Doliprane", "500mg", FormeMedicament.COMPRIME, null));
        service.mettreAJourStock(1L, m.id(), new StockUpdateRequest(20, 5, null));
        when(ordonnanceClient.getByCode("ORD-1")).thenReturn(ordonnance("ORD-1", "EMISE", m.id(), "Doliprane", 8));

        service.delivrer(new DelivranceRequest(1L, "ORD-1", null));

        assertEquals(12, service.consulterStock(1L).get(0).quantite());
        verify(ordonnanceClient).updateStatut(10L, "DELIVREE");
        verify(kafkaTemplate).send(eq("medicament.delivre"), anyString(), contains("ORD-1"));
        verify(kafkaTemplate, never()).send(eq("stock.faible"), anyString(), anyString());
    }

    @Test
    void stockInsuffisantLeve409() {
        MedicamentResponse m = service.creerMedicament(
                new MedicamentRequest("Amoxicilline", "1g", FormeMedicament.GELULE, null));
        service.mettreAJourStock(2L, m.id(), new StockUpdateRequest(3, 1, null));
        when(ordonnanceClient.getByCode("ORD-2")).thenReturn(ordonnance("ORD-2", "EMISE", m.id(), "Amoxicilline", 10));
        DelivranceRequest request = new DelivranceRequest(2L, "ORD-2", null);

        assertThrows(ConflictException.class, () -> service.delivrer(request));
        verify(kafkaTemplate, never()).send(eq("medicament.delivre"), anyString(), anyString());
    }

    @Test
    void ordonnanceDejaDelivreeLeve409() {
        MedicamentResponse m = service.creerMedicament(
                new MedicamentRequest("Ventoline", "100µg", FormeMedicament.AUTRE, null));
        service.mettreAJourStock(3L, m.id(), new StockUpdateRequest(10, 2, null));
        when(ordonnanceClient.getByCode("ORD-3")).thenReturn(ordonnance("ORD-3", "DELIVREE", m.id(), "Ventoline", 1));
        DelivranceRequest request = new DelivranceRequest(3L, "ORD-3", null);

        assertThrows(ConflictException.class, () -> service.delivrer(request));
    }

    @Test
    void stockFaiblePublieUnEvenement() {
        MedicamentResponse m = service.creerMedicament(
                new MedicamentRequest("Efferalgan", "500mg", FormeMedicament.COMPRIME, null));
        service.mettreAJourStock(4L, m.id(), new StockUpdateRequest(20, 5, 30L));
        when(ordonnanceClient.getByCode("ORD-4")).thenReturn(ordonnance("ORD-4", "EMISE", m.id(), "Efferalgan", 17));

        service.delivrer(new DelivranceRequest(4L, "ORD-4", 30L));

        verify(kafkaTemplate).send(eq("stock.faible"), anyString(), contains("\"quantite\":3"));
        verify(kafkaTemplate).send(eq("medicament.delivre"), anyString(), contains("ORD-4"));
    }
}