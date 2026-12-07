package com.mediflow.dossier.client.utilisateur;

import com.mediflow.dossier.client.utilisateur.dto.UtilisateurDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", configuration = UtilisateurClientConfig.class)
public interface UtilisateurClient {

    @GetMapping("/users/{id}")
    UtilisateurDto getUtilisateur(@PathVariable("id") Long id);
}