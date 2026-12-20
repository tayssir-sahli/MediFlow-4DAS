package com.mediflow.notification.event;

import java.time.LocalDateTime;

/**
 * Publié par Rendez-vous sur rdv.cree, rdv.annule et consultation.terminee.
 * annulePar et motif ne sont renseignés que pour rdv.annule.
 */
public record RdvEvent(Long rdvId, Long patientId, Long medecinId, LocalDateTime dateHeure,
                       Long annulePar, String motif) {
}
