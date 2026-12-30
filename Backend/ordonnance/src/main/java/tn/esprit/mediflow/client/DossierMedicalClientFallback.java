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
public class DossierMedicalClientFallback implements FallbackFactory<DossierMedicalClient> {

    private static final Logger log = LoggerFactory.getLogger(DossierMedicalClientFallback.class);

    @Override
    public DossierMedicalClient create(Throwable cause) {
        return patientId -> {
            if (cause instanceof FeignException.NotFound) {
                return List.of();   // pas de dossier = aucune allergie connue
            }
            log.warn("Dossier Médical indisponible (patient {}) : {}", patientId, cause.toString());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service Dossier Médical indisponible : la prescription est bloquée");
        };
    }
}