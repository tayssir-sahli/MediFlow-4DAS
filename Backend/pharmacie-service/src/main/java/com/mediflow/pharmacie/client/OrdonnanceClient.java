package com.mediflow.pharmacie.client;

import com.mediflow.pharmacie.client.dto.OrdonnanceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Appels synchrones vers ordonnance-service (trouvé par son nom dans Eureka). */
@FeignClient(name = "ordonnance-service", fallbackFactory = OrdonnanceClientFallbackFactory.class)
public interface OrdonnanceClient {

    @GetMapping("/ordonnances/code/{code}")
    OrdonnanceDto getByCode(@PathVariable("code") String code);

    @PatchMapping("/ordonnances/{id}/statut")
    OrdonnanceDto updateStatut(@PathVariable("id") Long id, @RequestParam("statut") String statut);
}