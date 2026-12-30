package com.mediflow.notification.client.utilisateur;

import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Volontairement sans @Configuration : elle ne s'applique qu'au client Utilisateurs. */
public class UtilisateurClientConfig {

    @Bean
    public ErrorDecoder utilisateurErrorDecoder() {
        return new UtilisateurErrorDecoder();
    }

    /** Recopie le jeton Keycloak de la requête en cours vers l'appel sortant (user-service est sécurisé). */
    @Bean
    public RequestInterceptor relaiDuJeton() {
        return template -> {
            RequestAttributes attributs = RequestContextHolder.getRequestAttributes();
            if (attributs instanceof ServletRequestAttributes servlet) {
                String jeton = servlet.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (jeton != null) {
                    template.header(HttpHeaders.AUTHORIZATION, jeton);
                }
            }
        };
    }
}
