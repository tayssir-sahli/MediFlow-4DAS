package tn.esprit.userservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;


@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "MediFlow - User Service",
                version = "1.0",
                description = "Gestion des utilisateurs (profils) avec Keycloak"
        ),
        servers = {
                @Server(
                        url = "http://localhost:9090/api/users",
                        description = "Via API Gateway"
                ),
                @Server(
                        url = "http://localhost:8081",
                        description = "Accès direct au User Service"
                )
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}

