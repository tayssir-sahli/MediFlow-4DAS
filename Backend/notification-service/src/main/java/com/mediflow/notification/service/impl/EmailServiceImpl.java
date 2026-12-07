package com.mediflow.notification.service.impl;

import com.mediflow.notification.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean actif;
    private final String expediteur;

    public EmailServiceImpl(ObjectProvider<JavaMailSender> mailSender,
                            @Value("${mediflow.mail.enabled:false}") boolean actif,
                            @Value("${mediflow.mail.from:notifications@mediflow.tn}") String expediteur) {
        this.mailSender = mailSender;
        this.actif = actif;
        this.expediteur = expediteur;
    }

    @Override
    public boolean envoyer(String destinataire, String sujet, String contenu) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (!actif || sender == null) {
            log.debug("Envoi d'email désactivé, email non envoyé à {}", destinataire);
            return false;
        }
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(expediteur);
        email.setTo(destinataire);
        email.setSubject("MediFlow - " + sujet);
        email.setText(contenu);
        try {
            sender.send(email);
            return true;
        } catch (MailException e) {
            // Un serveur SMTP en panne ne doit pas bloquer la notification dans l'application
            log.warn("Échec de l'envoi de l'email à {} : {}", destinataire, e.getMessage());
            return false;
        }
    }
}
