package com.mediflow.dossier.client.utilisateur.dto;

public record UtilisateurDto(
        Long id,
        String username,
        String nom,
        String prenom,
        String role,
        boolean actif)
{
}