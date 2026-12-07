package com.mediflow.dossier.exception;

/** Le service Utilisateurs ne connaît pas cet identifiant (réponse 404). */
public class UtilisateurIntrouvableException extends RuntimeException {
    public UtilisateurIntrouvableException(String message) {
        super(message);
    }
}