package com.mediflow.billing_service.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String method;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    private String status;

    private String transactionRef;

    private LocalDateTime paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    @JsonIgnore
    private Invoice invoice;

    public void setId(Long id) {
        this.id = id;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public void setRefund(Refund refund) {
        this.refund = refund;
    }

    public Long getId() {
        return id;
    }

    public String getMethod() {
        return method;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public Refund getRefund() {
        return refund;
    }

    @OneToOne(mappedBy = "payment", cascade = CascadeType.ALL)
    private Refund refund;
}