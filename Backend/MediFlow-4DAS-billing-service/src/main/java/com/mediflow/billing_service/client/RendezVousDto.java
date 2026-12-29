package com.mediflow.billing_service.client;

public record RendezVousDto(Long id, Long patientId, Long medecinId, String statut) {}