package com.mediflow.dossier.exception;

/** Le service Utilisateurs est injoignable ou son circuit est ouvert : à traduire en 503. */
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}