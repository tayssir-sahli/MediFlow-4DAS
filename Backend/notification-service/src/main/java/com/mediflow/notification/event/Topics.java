package com.mediflow.notification.event;

import java.util.List;

/** Noms des topics Kafka écoutés par le service Notifications. */
public final class Topics {

    public static final String USER_REGISTERED = "user.registered";
    public static final String RDV_CREE = "rdv.cree";
    public static final String RDV_ANNULE = "rdv.annule";
    public static final String CONSULTATION_TERMINEE = "consultation.terminee";
    public static final String ORDONNANCE_EMISE = "ordonnance.emise";
    public static final String MEDICAMENT_DELIVRE = "medicament.delivre";
    public static final String STOCK_FAIBLE = "stock.faible";
    public static final String FACTURE_CREEE = "facture.creee";
    public static final String PAIEMENT_CONFIRME = "paiement.confirme";

    /** Tous les topics, créés au démarrage s'ils n'existent pas encore. */
    public static final List<String> TOUS = List.of(USER_REGISTERED, RDV_CREE, RDV_ANNULE, CONSULTATION_TERMINEE,
            ORDONNANCE_EMISE, MEDICAMENT_DELIVRE, STOCK_FAIBLE, FACTURE_CREEE, PAIEMENT_CONFIRME);

    private Topics() {
    }
}
