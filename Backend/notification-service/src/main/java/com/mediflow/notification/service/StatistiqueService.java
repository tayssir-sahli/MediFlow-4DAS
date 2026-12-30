package com.mediflow.notification.service;

import com.mediflow.notification.dto.response.StatistiqueDetailResponse;
import com.mediflow.notification.dto.response.StatistiqueResponse;
import com.mediflow.notification.model.enums.TypeStatistique;

import java.util.List;

/** Compteurs des tableaux de bord, mis à jour au fil des événements Kafka. */
public interface StatistiqueService {

    String CLE_GLOBALE = "global";

    static String cleMedecin(Long medecinId) {
        return "medecin-" + medecinId;
    }

    /** Ajoute 1 au compteur (type, cle, periode), en le créant s'il n'existe pas. */
    void incrementer(TypeStatistique type, String cle, String periode);

    /** Tableau de bord de l'administrateur : compteurs de toute la plateforme. */
    List<StatistiqueResponse> getStatistiquesAdmin();

    /** Tableau de bord d'un médecin : ses rendez-vous et ses ordonnances. */
    List<StatistiqueResponse> getStatistiquesMedecin(Long medecinId);

    /** Tous les compteurs, filtrés par type et/ou clé quand ces paramètres ne sont pas null. */
    List<StatistiqueDetailResponse> getToutesLesStatistiques(TypeStatistique type, String cle);
}
