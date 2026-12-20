package com.mediflow.pharmacie.exception;


/** Donne a l'origine d'une reponse 503 : un service appele ne repond pas. */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}