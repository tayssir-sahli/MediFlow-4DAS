package com.mediflow.notification.event;

import java.math.BigDecimal;

/** Publié par Facturation & Paiement sur facture.creee et paiement.confirme. */
public record FactureEvent(Long factureId, String numero, Long patientId, BigDecimal montant) {
}
