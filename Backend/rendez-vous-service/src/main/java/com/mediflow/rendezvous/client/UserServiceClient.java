package com.mediflow.rendezvous.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Communication SYNCHRONE : rendez-vous-service → user-service.
 *
 * Avant de confirmer une réservation, rendez-vous interroge user-service pour
 * vérifier que le patient et le médecin existent et sont actifs.
 *
 * L'appel est bloquant : rendez-vous attend la réponse avant de répondre au client.
 * Si user-service est indisponible, le fallback {@link UserServiceClientFallback}
 * est invoqué à la place (Resilience4j CircuitBreaker).
 */
@FeignClient(
        name = "user-service",
        fallbackFactory = UserServiceClientFallback.class
)
public interface UserServiceClient {

    @GetMapping("/users/{id}")
    UserDto getUtilisateur(@PathVariable("id") Long id);
}
