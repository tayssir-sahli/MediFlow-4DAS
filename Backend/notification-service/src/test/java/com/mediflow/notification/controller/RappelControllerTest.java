package com.mediflow.notification.controller;

import com.mediflow.notification.dto.response.RappelResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.service.RappelService;
import com.mediflow.notification.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RappelController.class)
@Import(SecurityConfig.class)
class RappelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RappelService rappelService;

    @Test
    void getRappels_enAttente_renvoie200() throws Exception {
        when(rappelService.getRappels(false)).thenReturn(List.of(
                new RappelResponse("r1", 42L, 12L, LocalDateTime.of(2026, 11, 26, 10, 30), false)));

        mockMvc.perform(get("/notifications_service/rappels").param("envoye", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rdvId").value(42))
                .andExpect(jsonPath("$[0].envoye").value(false));
    }

    @Test
    void getRappel_inconnu_renvoie404() throws Exception {
        when(rappelService.getRappel("x")).thenThrow(new ResourceNotFoundException("Rappel introuvable : x"));

        mockMvc.perform(get("/notifications_service/rappels/x"))
                .andExpect(status().isNotFound());
    }

    @Test
    void envoyerRappels_renvoieLeNombreEnvoye() throws Exception {
        when(rappelService.envoyerRappelsDuLendemain(LocalDate.of(2026, 11, 25))).thenReturn(3);

        mockMvc.perform(post("/notifications_service/rappels/envoi").param("date", "2026-11-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modifiees").value(3));
    }

    @Test
    void envoyerRappels_dateInvalide_renvoie400() throws Exception {
        mockMvc.perform(post("/notifications_service/rappels/envoi").param("date", "demain"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(rappelService);
    }
}
