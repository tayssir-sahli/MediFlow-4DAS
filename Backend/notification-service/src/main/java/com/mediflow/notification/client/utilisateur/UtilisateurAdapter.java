package com.mediflow.notification.client.utilisateur;

import com.mediflow.notification.client.utilisateur.dto.UtilisateurDto;
import com.mediflow.notification.exception.ServiceIndisponibleException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Seul point d'accès au service Utilisateurs : le reste du code ne voit jamais Feign.
 * L'appel est une lecture (GET) : il peut être rejoué sans risque.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UtilisateurAdapter {

    private final UtilisateurClient client;

    @Retry(name = "utilisateurService", fallbackMethod = "utilisateurIndisponible")
    @CircuitBreaker(name = "utilisateurService")
    public UtilisateurDto getUtilisateur(Long id) {
        return client.getUtilisateur(id);
    }

    // ---------- Replis (appelés par Resilience4j, jamais directement) ----------

    private UtilisateurDto utilisateurIndisponible(Long id, FeignException e) {
        throw indisponible(id, e);
    }

    private UtilisateurDto utilisateurIndisponible(Long id, CallNotPermittedException e) {
        throw indisponible(id, e);
    }

    private ServiceIndisponibleException indisponible(Long id, Throwable cause) {
        log.warn("Service Utilisateurs indisponible (utilisateur {}) : {}", id, cause.getClass().getSimpleName());
        return new ServiceIndisponibleException("Le service Utilisateurs est indisponible", cause);
    }
}
