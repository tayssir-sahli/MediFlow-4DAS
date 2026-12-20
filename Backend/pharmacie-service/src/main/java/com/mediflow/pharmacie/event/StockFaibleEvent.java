package com.mediflow.pharmacie.event;

/** Publié sur stock.faible quand une quantité passe sous le seuil d'alerte (ou en rupture). */
public record StockFaibleEvent(Long stockId, Long pharmacieId, Long pharmacienId, String medicament,
                               int quantite, int seuilMinimum) {
}