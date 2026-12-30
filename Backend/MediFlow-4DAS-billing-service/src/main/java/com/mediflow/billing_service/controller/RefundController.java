package com.mediflow.billing_service.controller;

import com.mediflow.billing_service.model.Refund;
import com.mediflow.billing_service.repository.RefundRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/billing-service/refunds")
public class RefundController {

    private final RefundRepository refundRepository;

    public RefundController(RefundRepository refundRepository) {
        this.refundRepository = refundRepository;
    }

    @GetMapping
    public List<Refund> getAll() {
        return refundRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Refund> getById(@PathVariable Long id) {
        return refundRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Refund> create(@RequestBody Refund refund) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(refundRepository.save(refund));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Refund> update(@PathVariable Long id, @RequestBody Refund refund) {
        return refundRepository.findById(id)
                .map(existing -> {
                    refund.setId(id);
                    return ResponseEntity.ok(refundRepository.save(refund));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!refundRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        refundRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}