package com.mediflow.rendezvous.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mediflow.rendezvous.exception.ResourceNotFoundException;
import com.mediflow.rendezvous.exception.ServiceIndisponibleException;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * FallbackFactory : logs the real cause.
 * - 404 from user-service  → ResourceNotFoundException (user doesn't exist)
 * - anything else / timeout → ServiceIndisponibleException (service down)
 */
@Slf4j
@Component
public class UserServiceClientFallback implements FallbackFactory<UserServiceClient> {

    @Override
    public UserServiceClient create(Throwable cause) {
        return id -> {
            String msg = cause.getMessage();
            // FeignException.NotFound means user-service responded 404
            if (cause instanceof feign.FeignException.NotFound) {
                log.warn("[Feign] user id={} introuvable dans user-service", id);
                throw new ResourceNotFoundException("Utilisateur introuvable : " + id);
            }
            log.error("[Feign fallback] user-service indisponible (id={}): {}", id, msg);
            throw new ServiceIndisponibleException(
                    "Le service Utilisateurs est temporairement indisponible. Veuillez réessayer dans quelques instants.");
        };
    }
}
