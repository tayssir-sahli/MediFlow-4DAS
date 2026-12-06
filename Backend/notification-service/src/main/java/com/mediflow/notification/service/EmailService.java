package com.mediflow.notification.service;

/** Envoi des emails. Désactivé tant que mediflow.mail.enabled vaut false. */
public interface EmailService {

    /** Envoie un email. Renvoie true si l'email est parti, false sinon (désactivé ou erreur SMTP). */
    boolean envoyer(String destinataire, String sujet, String contenu);
}
