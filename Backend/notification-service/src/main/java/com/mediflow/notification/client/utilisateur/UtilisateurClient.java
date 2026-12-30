package com.mediflow.notification.client.utilisateur;

import com.mediflow.notification.client.utilisateur.dto.UtilisateurDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Client OpenFeign : le service est trouvé par son nom Eureka, sans URL ni port écrits en dur. */
@FeignClient(name = "user-service", configuration = UtilisateurClientConfig.class)
public interface UtilisateurClient {

    @GetMapping("/users/{id}")
    UtilisateurDto getUtilisateur(@PathVariable("id") Long id);
}
