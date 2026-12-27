package com.mediflow.billing_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "rendez-vous-service")
public interface RendezVousClient {
    @GetMapping("/rendez-vous/{id}")
    RendezVousDto getRendezVous(@PathVariable("id") Long id);
}