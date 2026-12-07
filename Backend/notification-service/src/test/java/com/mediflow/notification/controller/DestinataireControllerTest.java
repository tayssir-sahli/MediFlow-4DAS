package com.mediflow.notification.controller;

import com.mediflow.notification.dto.request.DestinataireRequest;
import com.mediflow.notification.dto.response.DestinataireResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.model.enums.Role;
import com.mediflow.notification.service.DestinataireService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DestinataireController.class)
class DestinataireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DestinataireService destinataireService;

    private static final DestinataireResponse SAMI =
            new DestinataireResponse(12L, "patient12@mediflow.tn", "Sami Ben Ali", Role.PATIENT);

    @Test
    void getDestinataires_parRole_renvoie200() throws Exception {
        when(destinataireService.getDestinataires(Role.PATIENT)).thenReturn(List.of(SAMI));

        mockMvc.perform(get("/destinataires").param("role", "PATIENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("patient12@mediflow.tn"));
    }

    @Test
    void getDestinataire_inconnu_renvoie404() throws Exception {
        when(destinataireService.getDestinataire(99L))
                .thenThrow(new ResourceNotFoundException("Destinataire introuvable : 99"));

        mockMvc.perform(get("/destinataires/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void enregistrer_valide_renvoie200() throws Exception {
        when(destinataireService.enregistrer(eq(12L), any(DestinataireRequest.class))).thenReturn(SAMI);

        mockMvc.perform(put("/destinataires/12").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patient12@mediflow.tn\",\"nom\":\"Sami Ben Ali\",\"role\":\"PATIENT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PATIENT"));
    }

    @Test
    void enregistrer_emailInvalide_renvoie400AvecDetails() throws Exception {
        mockMvc.perform(put("/destinataires/12").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"pas-un-email\",\"nom\":\"Sami\",\"role\":\"PATIENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value(org.hamcrest.Matchers.startsWith("email")));

        verifyNoInteractions(destinataireService);
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/destinataires/12"))
                .andExpect(status().isNoContent());

        verify(destinataireService).supprimer(12L);
    }
}
