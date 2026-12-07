package com.mediflow.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI notificationOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("MediFlow - API Notifications & Dashboard")
                .description("Microservice des notifications (email et temps réel) et des statistiques "
                        + "des tableaux de bord. Alimenté par les événements Kafka des autres services.")
                .version("v1")
                .contact(new Contact().name("Mohamed Ali Ben Lagha")));
    }
}
