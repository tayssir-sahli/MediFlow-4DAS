package com.mediflow.notification.model;

import com.mediflow.notification.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Copie locale des informations utiles pour joindre un utilisateur (email, rôle).
 * Alimentée par l'événement user.registered (asynchrone), ou à la demande par un appel
 * OpenFeign au service Utilisateurs (POST /destinataires/{userId}/synchroniser).
 */
@Document(collection = "destinataires")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Destinataire {

    @Id
    private Long userId;

    private String email;

    private String nom;

    @Indexed
    private Role role;
}
