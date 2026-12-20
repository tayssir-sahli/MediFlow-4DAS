package com.mediflow.pharmacie.event;

/** Noms des topics Kafka publiés par le service Pharmacie & Stock. */
public final class Topics {

    public static final String MEDICAMENT_DELIVRE = "medicament.delivre";
    public static final String STOCK_FAIBLE = "stock.faible";

    private Topics() {
    }
}