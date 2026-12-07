package com.mediflow.pharmacie.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pharmacieOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("MediFlow - Service Pharmacie & Stock")
                .description("Catalogue des medicaments, stock par pharmacie et delivrance des ordonnances")
                .version("1.0"));
    }
}
