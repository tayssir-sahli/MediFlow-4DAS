package com.mediflow.rendezvous.exception;

import java.time.LocalDateTime;

/** Format unifié de réponse en cas d'erreur. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String erreur,
        String message) {}
