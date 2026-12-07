package com.mediflow.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/** Rappel envoyé au patient la veille de son rendez-vous. Créé à la réception de rdv.cree. */
@Document(collection = "rappels_planifies")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RappelPlanifie {

    @Id
    private String id;

    @Indexed(unique = true)
    private Long rdvId;

    private Long patientId;

    @Indexed
    private LocalDateTime dateHeure;

    private boolean envoye;
}
