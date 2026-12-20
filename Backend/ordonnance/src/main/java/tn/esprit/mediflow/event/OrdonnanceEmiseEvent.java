package tn.esprit.mediflow.event;

public record OrdonnanceEmiseEvent(Long idOrdonnance, String code, Long patientId, Long medecinId) {
}