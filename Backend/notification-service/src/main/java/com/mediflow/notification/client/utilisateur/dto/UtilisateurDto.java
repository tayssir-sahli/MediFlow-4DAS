package com.mediflow.notification.client.utilisateur.dto;

/** Réponse de GET /users/{id} du service Utilisateurs (seuls les champs utiles sont lus). */
public record UtilisateurDto(
        Long id,
        String username,
        String email,
        String nom,
        String prenom,
        String role,
        boolean actif) {
}
