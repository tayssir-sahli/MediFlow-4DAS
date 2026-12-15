package tn.esprit.userservice.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record UpdateUserRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        String telephone,
        LocalDate dateNaissance,
        String specialite
) {}