package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.CompteurResponse;
import com.mediflow.notification.dto.response.NotificationResponse;
import com.mediflow.notification.dto.response.StatistiqueResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.model.enums.Canal;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.model.enums.TypeStatistique;
import com.mediflow.notification.service.NotificationService;
import com.mediflow.notification.service.StatistiqueService;
import com.mediflow.notification.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private StatistiqueService statistiqueService;

    private static NotificationResponse notificationExemple() {
        return new NotificationResponse("6745b2c1d4e5f6a7b8c9d0e1", 12L, TypeNotification.ORDONNANCE_EMISE,
                "Nouvelle ordonnance", "Votre ordonnance ORD-7F3K est disponible.", Canal.APP, false,
                LocalDateTime.of(2026, 11, 25, 10, 30));
    }

    @Test
    void getNotifications_renvoie200AvecLaListe() throws Exception {
        when(notificationService.getNotifications(12L)).thenReturn(List.of(notificationExemple()));

        mockMvc.perform(get("/notifications_service/notifications").param("userId", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("ORDONNANCE_EMISE"))
                .andExpect(jsonPath("$[0].lue").value(false));
    }

    @Test
    void getNotifications_sansUserId_renvoie400() throws Exception {
        mockMvc.perform(get("/notifications_service/notifications"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(notificationService);
    }

    @Test
    void compterNonLues_renvoieLeCompteur() throws Exception {
        when(notificationService.compterNonLues(12L)).thenReturn(new CompteurResponse(3));

        mockMvc.perform(get("/notifications_service/notifications/non-lues/count").param("userId", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nonLues").value(3));
    }

    @Test
    void marquerCommeLue_inconnue_renvoie404() throws Exception {
        when(notificationService.marquerCommeLue("x"))
                .thenThrow(new ResourceNotFoundException("Notification introuvable : x"));

        mockMvc.perform(patch("/notifications_service/notifications/x/lue"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Notification introuvable : x"));
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/notifications_service/notifications/6745b2c1d4e5f6a7b8c9d0e1"))
                .andExpect(status().isNoContent());

        verify(notificationService).supprimer("6745b2c1d4e5f6a7b8c9d0e1");
    }

    @Test
    void supprimer_inconnue_renvoie404() throws Exception {
        doThrow(new ResourceNotFoundException("Notification introuvable : x"))
                .when(notificationService).supprimer("x");

        mockMvc.perform(delete("/notifications_service/notifications/x"))
                .andExpect(status().isNotFound());
    }

    @Test
    void statistiquesAdmin_renvoieLesCompteurs() throws Exception {
        when(statistiqueService.getStatistiquesAdmin()).thenReturn(List.of(
                new StatistiqueResponse(TypeStatistique.ORDONNANCES_EMISES, "2026-11", 42)));

        mockMvc.perform(get("/notifications_service/notifications/stats/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("ORDONNANCES_EMISES"))
                .andExpect(jsonPath("$[0].valeur").value(42));
    }
}
