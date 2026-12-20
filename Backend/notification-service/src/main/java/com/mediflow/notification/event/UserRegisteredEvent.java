package com.mediflow.notification.event;

import com.mediflow.notification.model.enums.Role;

/** Publié par Utilisateurs sur user.registered. */
public record UserRegisteredEvent(Long userId, String email, String nom, Role role) {
}
