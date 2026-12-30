package com.mediflow.notification.service;

import com.mediflow.notification.dto.response.RappelResponse;

import java.time.LocalDate;
import java.util.List;

/** Rappels envoyés aux patients la veille de leur rendez-vous. */
public interface RappelService {

    /** Envoie les rappels des rendez-vous du lendemain de {@code aujourdhui}. Renvoie le nombre envoyé. */
    int envoyerRappelsDuLendemain(LocalDate aujourdhui);

    /** Tous les rappels par date de rendez-vous, ou seulement envoyés / non envoyés si {@code envoye} n'est pas null. */
    List<RappelResponse> getRappels(Boolean envoye);

    /** Lève ResourceNotFoundException si le rappel n'existe pas. */
    RappelResponse getRappel(String id);

    /** Lève ResourceNotFoundException si le rappel n'existe pas. */
    void supprimer(String id);
}
