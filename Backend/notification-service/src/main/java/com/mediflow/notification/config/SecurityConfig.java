package com.mediflow.notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Sécurité Keycloak (OAuth2 Resource Server, jetons JWT du realm mediflow).
 * <p>
 * Désactivée par défaut ({@code mediflow.securite.enabled=false}) pour la démonstration Swagger sans Keycloak.
 * Une fois activée : jeton obligatoire, statistiques globales réservées à ADMIN, statistiques médecin
 * réservées à MEDECIN et ADMIN. Swagger, la documentation, le WebSocket et /actuator/health restent publics.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PUBLIC = {
            "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/ws/**", "/actuator/health/**", "/error"
    };

    @Value("${mediflow.securite.enabled:false}")
    private boolean securiteActive;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (!securiteActive) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC).permitAll()
                        .requestMatchers(HttpMethod.GET, "/notifications_service/notifications/stats/admin")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/notifications_service/notifications/stats/medecin/**")
                        .hasAnyRole("MEDECIN", "ADMIN")
                        .requestMatchers("/notifications_service/statistiques/**",
                                "/notifications_service/evenements-traites/**",
                                "/notifications_service/evenements/**")
                        .hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtConverter())));
        return http.build();
    }

    /** Transforme realm_access.roles (Keycloak) en ROLE_xxx (Spring Security), comme user-service. */
    private JwtAuthenticationConverter keycloakJwtConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return List.<GrantedAuthority>of();
            }
            return roles.stream()
                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
        });
        return converter;
    }
}
