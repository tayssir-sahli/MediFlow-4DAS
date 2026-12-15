package com.mediflow.pharmacie.exception;

import java.time.LocalDateTime;

/** Format unique de reponse en cas d'erreur. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String erreur,
        String message) {
}
