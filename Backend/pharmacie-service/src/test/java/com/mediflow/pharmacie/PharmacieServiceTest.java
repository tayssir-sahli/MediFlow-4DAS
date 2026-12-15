package com.mediflow.pharmacie;

import com.mediflow.pharmacie.dto.request.DelivranceRequest;
import com.mediflow.pharmacie.dto.request.LigneDelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.request.StockUpdateRequest;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.exception.ConflictException;
import com.mediflow.pharmacie.model.enums.FormeMedicament;
import com.mediflow.pharmacie.service.PharmacieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void delivranceDecrementeLeStock() {
        MedicamentResponse m = service.creerMedicament(
                new MedicamentRequest("Doliprane", "500mg", FormeMedicament.COMPRIME, null));
        service.mettreAJourStock(1L, m.id(), new StockUpdateRequest(20, 5));

        service.delivrer(new DelivranceRequest(1L, "ORD-1", List.of(new LigneDelivranceRequest(m.id(), 8))));

        assertEquals(12, service.consulterStock(1L).get(0).quantite());
    }

    @Test
    void stockInsuffisantLeve409() {
        MedicamentResponse m = service.creerMedicament(
                new MedicamentRequest("Amoxicilline", "1g", FormeMedicament.GELULE, null));
        service.mettreAJourStock(2L, m.id(), new StockUpdateRequest(3, 1));

        assertThrows(ConflictException.class, () -> service.delivrer(
                new DelivranceRequest(2L, "ORD-2", List.of(new LigneDelivranceRequest(m.id(), 10)))));
    }
}
