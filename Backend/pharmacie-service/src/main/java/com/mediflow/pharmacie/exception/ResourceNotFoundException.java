package com.mediflow.pharmacie.exception;

/** Donne a l'origine d'une reponse 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
