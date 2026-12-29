package com.mediflow.billing_service.controller;

import com.mediflow.billing_service.model.Invoice;
import com.mediflow.billing_service.repository.InvoiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.mediflow.billing_service.service.BillingService;

import java.util.List;

@RestController
@RequestMapping("/billing-service/invoices")
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;
    private final BillingService billingService;

    public InvoiceController(InvoiceRepository invoiceRepository , BillingService billingService) {
        this.invoiceRepository = invoiceRepository;
        this.billingService = billingService;
    }

    @GetMapping
    public List<Invoice> getAll() {
        return invoiceRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getById(@PathVariable Long id) {
        return invoiceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Invoice> create(@RequestParam Long appointmentId,
                                          @RequestParam java.math.BigDecimal amount) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.creerFacture(appointmentId, amount));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Invoice> update(@PathVariable Long id, @RequestBody Invoice invoice) {
        return invoiceRepository.findById(id).map(existing -> {
            invoice.setId(id);
            return ResponseEntity.ok(invoiceRepository.save(invoice));
        }).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/{id}/payments")
    public Invoice pay(@PathVariable("id") Long id, @RequestParam("method") String method) {
        return billingService.payer(id, method);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!invoiceRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        invoiceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}