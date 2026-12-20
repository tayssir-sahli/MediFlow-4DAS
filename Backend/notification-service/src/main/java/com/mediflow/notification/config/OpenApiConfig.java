package com.mediflow.notification.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String JETON = "keycloak";

    @Bean
    public OpenAPI notificationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MediFlow - API Notifications & Dashboard")
                        .description("Microservice des notifications (email et temps réel) et des statistiques "
                                + "des tableaux de bord. Alimenté par les événements Kafka des autres services.")
                        .version("v1")
                        .contact(new Contact().name("Mohamed Ali Ben Lagha")))
                // Bouton « Authorize » de Swagger : coller le jeton Keycloak (sans le mot Bearer)
                .components(new Components().addSecuritySchemes(JETON, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(JETON));
    }
}
