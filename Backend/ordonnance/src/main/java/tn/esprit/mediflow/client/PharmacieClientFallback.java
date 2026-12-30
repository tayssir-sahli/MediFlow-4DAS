package tn.esprit.mediflow.client;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Component
public class PharmacieClientFallback implements FallbackFactory<PharmacieClient> {

    private static final Logger log = LoggerFactory.getLogger(PharmacieClientFallback.class);

    @Override
    public PharmacieClient create(Throwable cause) {
        return new PharmacieClient() {

            @Override
            public List<MedicamentDTO> getCatalogue() {
                throw indisponible(cause);
            }

            @Override
            public MedicamentDTO getMedicament(Long id) {
                if (cause instanceof FeignException.NotFound) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Médicament n°" + id + " introuvable dans le catalogue de la pharmacie");
                }
                throw indisponible(cause);
            }
        };
    }

    private ResponseStatusException indisponible(Throwable cause) {
        log.warn("Service Pharmacie indisponible : {}", cause.toString());
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Service Pharmacie indisponible : la sélection du médicament est impossible");
    }
}
