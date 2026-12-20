
package tn.esprit.mediflow.config;

import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springdoc.core.models.GroupedOpenApi;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI mediflowOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MediFlow API")
                        .description("API du service ordonnance")
                        .version("1.0"))
                .servers(List.of(
                new Server()
                        .url("http://localhost:9090/api")
                        .description("Via API Gateway"),
                new Server()
                        .url("http://localhost:8092")
                        .description("Accès direct au microservice")
                ));
    }

    // Groupe Ordonnance
    @Bean
    public GroupedOpenApi ordonnanceApi() {
        return GroupedOpenApi.builder()
                .group("Ordonnance")
                .pathsToMatch("/ordonnances/**")
                .build();
    }


    // Groupe Ligne Ordonnance
    @Bean
    public GroupedOpenApi ligneOrdonnanceApi() {
        return GroupedOpenApi.builder()
                .group("Ligne ordonnance")
                .pathsToMatch("/lignes-ordonnance/**")
                .build();
    }
}
