package com.mediflow.billing_service.messaging;

import java.math.BigDecimal;

public record FactureEvent(Long factureId, String numero, Long patientId, BigDecimal montant) {}