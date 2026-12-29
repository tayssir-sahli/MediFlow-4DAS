package com.mediflow.billing_service.repository;

import com.mediflow.billing_service.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByPatientId(Long patientId);

    List<Invoice> findByDoctorId(Long doctorId);
    boolean existsByAppointmentId(Long appointmentId);
}