package com.mediflow.rendezvous.exception;

/**
 * Levée quand un service distant (user-service…) ne répond pas.
 * Mappée en HTTP 503 par le GlobalExceptionHandler.
 */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
