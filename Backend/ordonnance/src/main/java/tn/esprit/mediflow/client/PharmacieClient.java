package tn.esprit.mediflow.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        name = "${mediflow.services.pharmacie.name:pharmacie-service}",
        url = "${mediflow.services.pharmacie.url:}",
        path = "/pharmacie",
        fallbackFactory = PharmacieClientFallback.class
)
public interface PharmacieClient {

    @GetMapping("/medicaments")
    List<MedicamentDTO> getCatalogue();

    @GetMapping("/medicaments/{id}")
    MedicamentDTO getMedicament(@PathVariable("id") Long id);
}
