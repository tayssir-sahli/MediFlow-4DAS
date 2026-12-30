package com.mediflow.notification.model.enums;

/** Motif d'une notification : un type par événement reçu, plus le rappel planifié. */
public enum TypeNotification {
    INSCRIPTION,
    RDV_CONFIRME,
    RDV_ANNULE,
    RAPPEL_RDV,
    CONSULTATION_TERMINEE,
    ORDONNANCE_EMISE,
    MEDICAMENT_DELIVRE,
    STOCK_FAIBLE,
    FACTURE_CREEE,
    PAIEMENT_CONFIRME
}
