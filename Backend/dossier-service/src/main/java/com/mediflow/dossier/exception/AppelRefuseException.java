package com.mediflow.dossier.exception;

/** Le service Utilisateurs a refusé l'appel (401 jeton absent ou invalide, 403 accès interdit...). */
public class AppelRefuseException extends RuntimeException {

    private final int statut;

    public AppelRefuseException(int statut, String message) {
        super(message);
        this.statut = statut;
    }

    public int getStatut() {
        return statut;
    }
}