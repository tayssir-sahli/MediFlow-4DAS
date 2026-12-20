package com.mediflow.notification.service;

import com.mediflow.notification.event.FactureEvent;
import com.mediflow.notification.event.MedicamentDelivreEvent;
import com.mediflow.notification.event.OrdonnanceEmiseEvent;
import com.mediflow.notification.event.RdvEvent;
import com.mediflow.notification.event.StockFaibleEvent;
import com.mediflow.notification.event.UserRegisteredEvent;

/**
 * Transforme chaque événement Kafka en notifications et en statistiques.
 * Chaque méthode est idempotente : un même événement reçu deux fois n'est traité qu'une fois.
 */
public interface EvenementService {

    void traiterUserRegistered(UserRegisteredEvent event);

    void traiterRdvCree(RdvEvent event);

    void traiterRdvAnnule(RdvEvent event);

    void traiterConsultationTerminee(RdvEvent event);

    void traiterOrdonnanceEmise(OrdonnanceEmiseEvent event);

    void traiterMedicamentDelivre(MedicamentDelivreEvent event);

    void traiterStockFaible(StockFaibleEvent event);

    void traiterFactureCreee(FactureEvent event);

    void traiterPaiementConfirme(FactureEvent event);
}
