package com.mediflow.dossier.messaging;



import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.mediflow.dossier.dto.request.ConsultationRequest;
import com.mediflow.dossier.exception.EvenementInvalideException;
import com.mediflow.dossier.service.DossierService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConsultationTermineeListenerTest {

    private final DossierService service = mock(DossierService.class);
    private final ObjectMapper mapper = JsonMapper.builder().findAndAddModules().build();
    private final ConsultationTermineeListener listener = new ConsultationTermineeListener(service, mapper);

    private static final String MESSAGE_VALIDE = """
            {"rdvId":45,"patientId":3,"medecinId":4,"dateConsultation":"2026-12-13T16:22:19",
             "diagnostic":"Gastrite","compteRendu":"Traitement de 7 jours"}
            """;

    @Test
    void messageValide_appelleLeServiceAvecLesBonnesValeurs() {
        when(service.ajouterConsultationDeRendezVous(eq(3L), eq(45L), any())).thenReturn(true);

        listener.recevoir(MESSAGE_VALIDE);

        ArgumentCaptor<ConsultationRequest> captor = ArgumentCaptor.forClass(ConsultationRequest.class);
        verify(service).ajouterConsultationDeRendezVous(eq(3L), eq(45L), captor.capture());
        assertEquals(LocalDateTime.of(2026, 12, 13, 16, 22, 19), captor.getValue().date());
        assertEquals("Gastrite", captor.getValue().diagnostic());
        assertEquals("Traitement de 7 jours", captor.getValue().notes());
    }

    @Test
    void evenementDejaTraite_neLevePasDErreur() {
        when(service.ajouterConsultationDeRendezVous(eq(3L), eq(45L), any())).thenReturn(false);

        assertDoesNotThrow(() -> listener.recevoir(MESSAGE_VALIDE));
    }

    @Test
    void champInconnu_estIgnore() {
        String message = """
                {"rdvId":45,"patientId":3,"medecinId":4,"dateConsultation":"2026-12-13T16:22:19",
                 "diagnostic":"Gastrite","compteRendu":"x","montant":50.0}
                """;
        when(service.ajouterConsultationDeRendezVous(eq(3L), eq(45L), any())).thenReturn(true);

        assertDoesNotThrow(() -> listener.recevoir(message));
    }

    @Test
    void jsonIllisible_leveUneEvenementInvalideException() {
        assertThrows(EvenementInvalideException.class, () -> listener.recevoir("ceci n'est pas du json"));
        verifyNoInteractions(service);
    }

    @Test
    void champObligatoireManquant_leveUneEvenementInvalideException() {
        String sansRdvId = """
                {"patientId":3,"dateConsultation":"2026-12-13T16:22:19","diagnostic":"Gastrite"}
                """;

        assertThrows(EvenementInvalideException.class, () -> listener.recevoir(sansRdvId));
        verifyNoInteractions(service);
    }
}