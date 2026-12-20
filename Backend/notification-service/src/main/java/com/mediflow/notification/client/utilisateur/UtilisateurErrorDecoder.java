package com.mediflow.notification.client.utilisateur;

import com.mediflow.notification.exception.AppelRefuseException;
import com.mediflow.notification.exception.ResourceNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;

/** Traduit les réponses d'erreur du service Utilisateurs en exceptions métier. */
public class UtilisateurErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder parDefaut = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        int statut = response.status();
        if (statut == 404) {
            return new ResourceNotFoundException("Utilisateur introuvable dans le service Utilisateurs");
        }
        if (statut >= 400 && statut < 500) {
            return new AppelRefuseException(statut, "Appel au service Utilisateurs refusé (" + statut + ")");
        }
        // 5xx : exception Feign standard, qui déclenche les reprises et le circuit breaker
        return parDefaut.decode(methodKey, response);
    }
}
