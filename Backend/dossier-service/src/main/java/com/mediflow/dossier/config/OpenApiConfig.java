
package com.mediflow.dossier.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SCHEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI dossierOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MediFlow - API Dossier Médical")
                        .description("Microservice de gestion du dossier médical numérique : allergies, "
                                + "antécédents, consultations et documents d'un patient.")
                        .version("v1")
                        .contact(new Contact().name("Tayssir")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:9090/api")
                                .description("Via API Gateway"),
                        new Server()
                                .url("http://localhost:8083")
                                .description("Accès direct au microservice")
                ))
                .components(new Components().addSecuritySchemes(SCHEMA_JWT,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(SCHEMA_JWT));
    }
}
