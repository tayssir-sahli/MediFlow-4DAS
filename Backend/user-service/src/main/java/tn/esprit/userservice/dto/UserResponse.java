package tn.esprit.userservice.dto;

import tn.esprit.userservice.entity.Role;
import tn.esprit.userservice.entity.UserProfile;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String keycloakId,
        String username,
        String email,
        String nom,
        String prenom,
        String telephone,
        Role role,
        LocalDate dateNaissance,
        String specialite,
        boolean actif
) {
    public static UserResponse from(UserProfile u) {
        return new UserResponse(
                u.getId(), u.getKeycloakId(), u.getUsername(), u.getEmail(),
                u.getNom(), u.getPrenom(), u.getTelephone(), u.getRole(),
                u.getDateNaissance(), u.getSpecialite(), u.isActif()
        );
    }
}