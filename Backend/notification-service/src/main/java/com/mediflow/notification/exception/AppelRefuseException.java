package com.mediflow.notification.exception;

import lombok.Getter;

/** Le service appelé a refusé la requête (401, 403...) : le code est renvoyé tel quel. */
@Getter
public class AppelRefuseException extends RuntimeException {

    private final int statut;

    public AppelRefuseException(int statut, String message) {
        super(message);
        this.statut = statut;
    }
}
