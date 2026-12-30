package com.mediflow.dossier.exception;

/** Le patient demandé n'existe pas, n'a pas le rôle PATIENT, ou son compte est désactivé. */
public class PatientInvalideException extends RuntimeException {
    public PatientInvalideException(String message) {
        super(message);
    }
}