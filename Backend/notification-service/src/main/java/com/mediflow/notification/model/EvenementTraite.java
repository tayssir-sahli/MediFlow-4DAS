package com.mediflow.notification.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Trace des événements Kafka déjà traités : un événement reçu deux fois
 * (redémarrage, nouvelle tentative) ne crée ni doublon ni double comptage.
 */
@Document(collection = "evenements_traites")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EvenementTraite {

    /** Clé métier unique, par exemple "rdv.cree:42". */
    @Id
    private String cle;

    private LocalDateTime dateTraitement;
}
