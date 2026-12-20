package tn.esprit.userservice.dto;

import jakarta.validation.constraints.*;
import tn.esprit.userservice.entity.Role;

import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String nom,
        @NotBlank String prenom,
        String telephone,
        @NotNull Role role,
        LocalDate dateNaissance,
        String specialite
) {}