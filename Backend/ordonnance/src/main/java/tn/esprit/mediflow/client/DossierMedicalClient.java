package tn.esprit.mediflow.client;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        name = "${mediflow.services.dossier.name:dossier-service}",
        url = "${mediflow.services.dossier.url:}",
        path = "/dossiers",
        fallbackFactory = DossierMedicalClientFallback.class
)
public interface DossierMedicalClient {

    @GetMapping("/{patientId}/allergies")
    List<AllergieDTO> getAllergies(@PathVariable("patientId") Long patientId);
}
