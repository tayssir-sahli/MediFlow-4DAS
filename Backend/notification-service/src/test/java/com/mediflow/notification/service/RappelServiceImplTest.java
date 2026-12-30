package com.mediflow.notification.service;

import com.mediflow.notification.model.RappelPlanifie;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.repository.RappelPlanifieRepository;
import com.mediflow.notification.service.impl.RappelServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RappelServiceImplTest {

    @Mock
    private RappelPlanifieRepository repository;
    @Mock
    private EnvoiService envoiService;

    @InjectMocks
    private RappelServiceImpl service;

    @Test
    void envoieLesRappelsDuLendemain_etLesMarqueEnvoyes() {
        RappelPlanifie rappel = RappelPlanifie.builder().rdvId(42L).patientId(12L)
                .dateHeure(LocalDateTime.of(2026, 11, 26, 10, 30)).envoye(false).build();
        when(repository.findByEnvoyeFalseAndDateHeureGreaterThanEqualAndDateHeureLessThan(
                LocalDateTime.of(2026, 11, 26, 0, 0), LocalDateTime.of(2026, 11, 27, 0, 0)))
                .thenReturn(List.of(rappel));

        int envoyes = service.envoyerRappelsDuLendemain(LocalDate.of(2026, 11, 25));

        assertEquals(1, envoyes);
        assertTrue(rappel.isEnvoye());
        verify(envoiService).notifier(eq(12L), eq(TypeNotification.RAPPEL_RDV), anyString(), anyString());
        verify(repository).save(rappel);
    }
}
