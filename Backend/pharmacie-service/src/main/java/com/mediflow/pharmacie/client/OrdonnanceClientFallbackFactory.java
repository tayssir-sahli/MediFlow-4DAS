package com.mediflow.pharmacie.client;

import com.mediflow.pharmacie.client.dto.OrdonnanceDto;
import com.mediflow.pharmacie.exception.ResourceNotFoundException;
import com.mediflow.pharmacie.exception.ServiceUnavailableException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/** Appelé quand l'appel échoue : traduit l'erreur en exception claire (404 ou 503). */
@Component
public class OrdonnanceClientFallbackFactory implements FallbackFactory<OrdonnanceClient> {

    private static final Logger log = LoggerFactory.getLogger(OrdonnanceClientFallbackFactory.class);

    @Override
    public OrdonnanceClient create(Throwable cause) {
        return new OrdonnanceClient() {
            @Override
            public OrdonnanceDto getByCode(String code) {
                throw traduire(cause);
            }

            @Override
            public OrdonnanceDto updateStatut(Long id, String statut) {
                throw traduire(cause);
            }
        };
    }

    private RuntimeException traduire(Throwable cause) {
        FeignException feign = trouverFeignException(cause);
        if (feign != null && feign.status() == 404) {
            return new ResourceNotFoundException("Ordonnance introuvable");
        }
        log.error("Appel au service Ordonnances en echec : {}", cause.toString());
        return new ServiceUnavailableException("Le service Ordonnances est indisponible, reessayez plus tard");
    }

    private FeignException trouverFeignException(Throwable cause) {
        Throwable courant = cause;
        while (courant != null) {
            if (courant instanceof FeignException feign) {
                return feign;
            }
            courant = courant.getCause();
        }
        return null;
    }
}
