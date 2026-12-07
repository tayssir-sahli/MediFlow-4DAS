package com.mediflow.dossier.client.utilisateur;

import com.mediflow.dossier.exception.AppelRefuseException;
import com.mediflow.dossier.exception.UtilisateurIntrouvableException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class UtilisateurErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder parDefaut = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        int statut = response.status();

        if (statut == 404) {
            return new UtilisateurIntrouvableException("Utilisateur introuvable");
        }
        if (statut >= 400 && statut < 500) {
            return new AppelRefuseException(statut,
                    "Appel au service Utilisateurs refusé (" + statut + ")");
        }
        // 5xx et pannes : exception Feign standard, qui déclenchera les reprises et le circuit breaker
        return parDefaut.decode(methodKey, response);
    }
}
