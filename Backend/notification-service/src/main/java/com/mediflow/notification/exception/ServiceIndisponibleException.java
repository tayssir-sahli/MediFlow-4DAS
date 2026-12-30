package com.mediflow.notification.exception;

/** Un service appelé en synchrone (Feign) ne répond pas : renvoyé en 503. */
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
