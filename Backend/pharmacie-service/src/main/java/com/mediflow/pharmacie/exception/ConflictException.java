package com.mediflow.pharmacie.exception;

/** Donne a l'origine d'une reponse 409 : stock insuffisant, ordonnance deja delivree, doublon. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
