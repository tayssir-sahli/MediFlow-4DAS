package com.mediflow.pharmacie.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pharmacieOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                    .title("MediFlow - Service Pharmacie & Stock")
                    .description("Catalogue des medicaments, stock par pharmacie et delivrance des ordonnances")
                    .version("1.0"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:9090/api")
                                .description("Via API Gateway"),
                        new Server()
                                .url("http://localhost:8085")
                                .description("Accès direct au microservice")
                ));
    }
}
