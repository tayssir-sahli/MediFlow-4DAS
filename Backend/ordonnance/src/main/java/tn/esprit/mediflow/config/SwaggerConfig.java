
package tn.esprit.mediflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springdoc.core.models.GroupedOpenApi;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI mediflowOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MediFlow API")
                        .description("API du service ordonnance")
                        .version("1.0"));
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
