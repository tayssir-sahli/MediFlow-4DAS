package com.mediflow.billing_service.repository;

import com.mediflow.billing_service.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}