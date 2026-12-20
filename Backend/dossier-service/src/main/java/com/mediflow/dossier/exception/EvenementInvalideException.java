package com.mediflow.dossier.exception;


/** Message Kafka illisible ou incomplet : inutile de le rejouer. */
public class EvenementInvalideException extends RuntimeException {
    public EvenementInvalideException(String message) {
        super(message);
    }
}
