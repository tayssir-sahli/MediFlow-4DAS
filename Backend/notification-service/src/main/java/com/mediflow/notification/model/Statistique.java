package com.mediflow.notification.model;

import com.mediflow.notification.model.enums.TypeStatistique;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Compteur d'un tableau de bord, incrémenté à chaque événement.
 * cle = "global", "medecin-5" ou "pharmacie-3" ; periode = "2026-11-25" (jour) ou "2026-11" (mois).
 */
@Document(collection = "statistiques")
@CompoundIndex(name = "type_cle_periode_idx", def = "{'type': 1, 'cle': 1, 'periode': 1}", unique = true)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Statistique {

    @Id
    private String id;

    private TypeStatistique type;

    private String cle;

    private String periode;

    private long valeur;
}
