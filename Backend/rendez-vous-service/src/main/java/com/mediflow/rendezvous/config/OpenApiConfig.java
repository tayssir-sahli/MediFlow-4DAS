
package com.mediflow.rendezvous.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MediFlow – Rendez-Vous Service")
                        .description("API de gestion des disponibilités et des rendez-vous médicaux")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:9090/api/rendez-vous")
                                .description("Via API Gateway"),
                        new Server()
                                .url("http://localhost:8086")
                                .description("Accès direct au microservice")
                ));
    }
}
