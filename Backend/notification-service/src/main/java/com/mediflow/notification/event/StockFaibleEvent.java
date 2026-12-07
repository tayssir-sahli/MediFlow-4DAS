package com.mediflow.notification.event;

/** Publié par Pharmacie & Stock sur stock.faible quand une quantité passe sous le seuil. */
public record StockFaibleEvent(Long stockId, Long pharmacieId, Long pharmacienId, String medicament,
                               int quantite, int seuilMinimum) {
}
