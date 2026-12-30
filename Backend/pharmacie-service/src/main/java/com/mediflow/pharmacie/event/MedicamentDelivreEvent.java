package com.mediflow.pharmacie.event;

/** Publié sur medicament.delivre : mêmes champs que ceux attendus par le service Notifications. */
public record MedicamentDelivreEvent(
        Long delivranceId,
        String codeOrdonnance,
        Long patientId,
        Long pharmacieId)
{ }