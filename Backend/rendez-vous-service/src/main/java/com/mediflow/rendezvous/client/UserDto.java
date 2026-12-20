package com.mediflow.rendezvous.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Projection minimale de UserResponse renvoyée par user-service.
 * @JsonIgnoreProperties ignore les champs supplémentaires (keycloakId, telephone, etc.)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDto(
        Long id,
        String nom,
        String prenom,
        String email,
        String role,
        boolean actif
) {}
