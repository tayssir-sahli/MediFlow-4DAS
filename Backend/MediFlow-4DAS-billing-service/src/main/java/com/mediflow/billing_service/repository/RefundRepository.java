package com.mediflow.billing_service.repository;

import com.mediflow.billing_service.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundRepository extends JpaRepository<Refund, Long> {
}
