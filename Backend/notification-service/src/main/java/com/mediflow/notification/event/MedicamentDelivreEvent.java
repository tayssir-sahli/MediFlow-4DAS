package com.mediflow.notification.event;

/** Publié par Pharmacie & Stock sur medicament.delivre. */
public record MedicamentDelivreEvent(Long delivranceId, String codeOrdonnance, Long patientId, Long pharmacieId) {
}
