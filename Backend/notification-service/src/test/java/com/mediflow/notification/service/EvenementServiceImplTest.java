package com.mediflow.notification.service;

import com.mediflow.notification.event.RdvEvent;
import com.mediflow.notification.event.StockFaibleEvent;
import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.EvenementTraite;
import com.mediflow.notification.model.RappelPlanifie;
import com.mediflow.notification.model.enums.Role;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.model.enums.TypeStatistique;
import com.mediflow.notification.repository.DestinataireRepository;
import com.mediflow.notification.repository.EvenementTraiteRepository;
import com.mediflow.notification.repository.RappelPlanifieRepository;
import com.mediflow.notification.service.impl.EvenementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvenementServiceImplTest {

    private static final LocalDateTime DATE_RDV = LocalDateTime.of(2026, 12, 3, 10, 30);

    @Mock
    private EnvoiService envoiService;
    @Mock
    private StatistiqueService statistiqueService;
    @Mock
    private DestinataireRepository destinataireRepository;
    @Mock
    private RappelPlanifieRepository rappelRepository;
    @Mock
    private EvenementTraiteRepository evenementTraiteRepository;

    private EvenementServiceImpl service;

    @BeforeEach
    void setUp() {
        Clock horloge = Clock.fixed(Instant.parse("2026-11-25T09:00:00Z"), ZoneId.of("UTC"));
        service = new EvenementServiceImpl(envoiService, statistiqueService, destinataireRepository,
                rappelRepository, evenementTraiteRepository, horloge);
    }

    // ---------- rdv.cree ----------

    @Test
    void rdvCree_previentPatientEtMedecin_planifieLeRappel_etCompte() {
        service.traiterRdvCree(new RdvEvent(42L, 12L, 5L, DATE_RDV, null, null));

        verify(envoiService).notifier(eq(12L), eq(TypeNotification.RDV_CONFIRME), anyString(), anyString());
        verify(envoiService).notifier(eq(5L), eq(TypeNotification.RDV_CONFIRME), anyString(), anyString());

        ArgumentCaptor<RappelPlanifie> rappel = ArgumentCaptor.forClass(RappelPlanifie.class);
        verify(rappelRepository).save(rappel.capture());
        assertEquals(42L, rappel.getValue().getRdvId());
        assertEquals(DATE_RDV, rappel.getValue().getDateHeure());

        verify(statistiqueService).incrementer(TypeStatistique.RDV_PAR_JOUR, "global", "2026-12-03");
        verify(statistiqueService).incrementer(TypeStatistique.RDV_PAR_JOUR, "medecin-5", "2026-12-03");
    }

    @Test
    void rdvCree_recuDeuxFois_nEstTraiteQuUneFois() {
        when(evenementTraiteRepository.insert(any(EvenementTraite.class)))
                .thenReturn(null)
                .thenThrow(new DuplicateKeyException("rdv.cree:42"));

        service.traiterRdvCree(new RdvEvent(42L, 12L, 5L, DATE_RDV, null, null));
        service.traiterRdvCree(new RdvEvent(42L, 12L, 5L, DATE_RDV, null, null));

        verify(envoiService, times(2)).notifier(any(), any(), anyString(), anyString());
        verify(statistiqueService, times(2)).incrementer(any(), anyString(), anyString());
    }

    @Test
    void rdvCree_incomplet_estIgnore() {
        service.traiterRdvCree(new RdvEvent(42L, null, 5L, DATE_RDV, null, null));

        verifyNoInteractions(envoiService, statistiqueService, rappelRepository, evenementTraiteRepository);
    }

    @Test
    void rdvCree_enErreur_retireLaTracePourQueKafkaRetente() {
        doThrow(new IllegalStateException("MongoDB indisponible"))
                .when(envoiService).notifier(any(), any(), anyString(), anyString());

        assertThrows(IllegalStateException.class,
                () -> service.traiterRdvCree(new RdvEvent(42L, 12L, 5L, DATE_RDV, null, null)));

        verify(evenementTraiteRepository).deleteById("rdv.cree:42");
    }

    // ---------- rdv.annule ----------

    @Test
    void rdvAnnuleParLeMedecin_previentSeulementLePatient_etSupprimeLeRappel() {
        service.traiterRdvAnnule(new RdvEvent(42L, 12L, 5L, DATE_RDV, 5L, "Médecin absent"));

        verify(rappelRepository).deleteByRdvId(42L);
        verify(envoiService).notifier(eq(12L), eq(TypeNotification.RDV_ANNULE), anyString(), anyString());
        verify(envoiService, never()).notifier(eq(5L), any(), anyString(), anyString());
    }

    // ---------- stock.faible ----------

    @Test
    void stockFaible_alerteLePharmacienEtLesAdministrateurs() {
        when(destinataireRepository.findByRole(Role.ADMIN)).thenReturn(List.of(
                Destinataire.builder().userId(1L).role(Role.ADMIN).build(),
                Destinataire.builder().userId(2L).role(Role.ADMIN).build()));

        service.traiterStockFaible(new StockFaibleEvent(7L, 3L, 30L, "Doliprane 500", 4, 10));

        verify(envoiService).notifier(eq(30L), eq(TypeNotification.STOCK_FAIBLE), anyString(), anyString());
        verify(envoiService).notifier(eq(1L), eq(TypeNotification.STOCK_FAIBLE), anyString(), anyString());
        verify(envoiService).notifier(eq(2L), eq(TypeNotification.STOCK_FAIBLE), anyString(), anyString());
        verify(statistiqueService).incrementer(TypeStatistique.ALERTES_STOCK, "global", "2026-11");
    }
}
