package com.mediflow.notification.event;

/** Publié par Ordonnances sur ordonnance.emise. */
public record OrdonnanceEmiseEvent(Long ordonnanceId, String code, Long patientId, Long medecinId) {
}
