package com.mediflow.notification.controller;

import com.mediflow.notification.config.SecurityConfig;
import com.mediflow.notification.dto.response.PublicationResponse;
import com.mediflow.notification.service.PublicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicationController.class)
@Import(SecurityConfig.class)
class PublicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PublicationService publicationService;

    @Test
    void publier_renvoie202() throws Exception {
        when(publicationService.publier(eq("rdv.cree"), anyMap()))
                .thenReturn(new PublicationResponse("rdv.cree", 0, 3, "{\"rdvId\":42}"));

        mockMvc.perform(post("/notifications_service/evenements/rdv.cree")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rdvId\": 42}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.offset").value(3));
    }

    @Test
    void publier_topicInconnu_renvoie400() throws Exception {
        when(publicationService.publier(eq("inconnu"), anyMap()))
                .thenThrow(new IllegalArgumentException("Topic inconnu : 'inconnu'"));

        mockMvc.perform(post("/notifications_service/evenements/inconnu")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
