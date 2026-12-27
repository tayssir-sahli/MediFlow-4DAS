package com.mediflow.billing_service.service;

import com.mediflow.billing_service.client.*;
import com.mediflow.billing_service.messaging.BillingEvent;
import com.mediflow.billing_service.messaging.FactureEvent;
import com.mediflow.billing_service.model.*;
import com.mediflow.billing_service.repository.InvoiceRepository;
import com.mediflow.billing_service.repository.PaymentRepository;
import feign.FeignException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BillingService {

    private final InvoiceRepository invoices;
    private final PaymentRepository payments;
    private final UserClient users;
    private final RendezVousClient rendezVous;
    private final ApplicationEventPublisher events;

    public BillingService(InvoiceRepository invoices, PaymentRepository payments,
                          UserClient users, RendezVousClient rendezVous,
                          ApplicationEventPublisher events) {
        this.invoices = invoices;
        this.payments = payments;
        this.users = users;
        this.rendezVous = rendezVous;
        this.events = events;
    }

    @Transactional
    public Invoice creerFacture(Long appointmentId, BigDecimal amount) {
        if (amount.signum() <= 0)
            throw erreur(HttpStatus.BAD_REQUEST, "Montant invalide");
        if (invoices.existsByAppointmentId(appointmentId))
            throw erreur(HttpStatus.CONFLICT, "Rendez-vous déjà facturé");

        RendezVousDto rdv;
        try {
            rdv = rendezVous.getRendezVous(appointmentId);
            verifier(users.getUser(rdv.patientId()), "PATIENT");
            verifier(users.getUser(rdv.medecinId()), "MEDECIN");
        } catch (FeignException.NotFound e) {
            throw erreur(HttpStatus.NOT_FOUND, "Rendez-vous ou utilisateur introuvable");
        } catch (FeignException e) {
            throw erreur(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible");
        }

        if (!"TERMINE".equals(rdv.statut()))
            throw erreur(HttpStatus.CONFLICT, "Consultation non terminée");

        Invoice f = new Invoice();
        f.setNumber("FAC-" + UUID.randomUUID().toString().substring(0, 8));
        f.setAppointmentId(appointmentId);
        f.setPatientId(rdv.patientId());
        f.setDoctorId(rdv.medecinId());
        f.setAmount(amount);
        f.setIssuedAt(LocalDateTime.now());
        f.setDueDate(LocalDate.now().plusDays(30));
        invoices.save(f);

        annoncer("facture.creee", f);
        return f;
    }

    @Transactional
    public Invoice payer(Long invoiceId, String method) {
        Invoice f = invoices.findById(invoiceId)
                .orElseThrow(() -> erreur(HttpStatus.NOT_FOUND, "Facture introuvable"));
        if (f.getStatus() != InvoiceStatus.PENDING)
            throw erreur(HttpStatus.CONFLICT, "Facture non payable");

        Payment p = new Payment();
        p.setInvoice(f);
        p.setAmount(f.getAmount());
        p.setMethod(method);
        p.setStatus("CONFIRMED");
        p.setPaidAt(LocalDateTime.now());
        payments.save(p);
        f.setStatus(InvoiceStatus.PAID);

        annoncer("paiement.confirme", f);
        return f;
    }

    private void annoncer(String topic, Invoice f) {
        events.publishEvent(new BillingEvent(topic,
                new FactureEvent(f.getId(), f.getNumber(), f.getPatientId(), f.getAmount())));
    }

    private void verifier(UserDto u, String role) {
        if (!u.actif() || !role.equals(u.role()))
            throw erreur(HttpStatus.BAD_REQUEST, role + " invalide");
    }

    private ResponseStatusException erreur(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}