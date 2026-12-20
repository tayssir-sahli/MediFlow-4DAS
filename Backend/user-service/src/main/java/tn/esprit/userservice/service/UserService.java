package tn.esprit.userservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.userservice.dto.RegisterRequest;
import tn.esprit.userservice.dto.UpdateUserRequest;
import tn.esprit.userservice.dto.UserResponse;
import tn.esprit.userservice.entity.Role;
import tn.esprit.userservice.entity.UserProfile;
import tn.esprit.userservice.repository.UserProfileRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository repository;
    private final KeycloakAdminService keycloak;

    /** Inscription publique : uniquement pour un patient. */
    public UserResponse register(RegisterRequest r) {
        if (r.role() != Role.PATIENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "L'inscription publique est réservée aux patients");
        }
        return createUser(r);
    }

    /** Création d'un compte (tous rôles), réservée à l'administrateur. */
    public UserResponse createUser(RegisterRequest r) {
        if (repository.existsByEmail(r.email()) || repository.existsByUsername(r.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Username ou email déjà utilisé");
        }

        String keycloakId = keycloak.createUser(r);
        try {
            keycloak.assignRealmRole(keycloakId, r.role().name());

            UserProfile profile = UserProfile.builder()
                    .keycloakId(keycloakId)
                    .username(r.username())
                    .email(r.email())
                    .nom(r.nom())
                    .prenom(r.prenom())
                    .telephone(r.telephone())
                    .role(r.role())
                    .dateNaissance(r.dateNaissance())
                    .specialite(r.specialite())
                    .build();
            return UserResponse.from(repository.save(profile));
        } catch (RuntimeException e) {
            // On annule la création Keycloak pour ne pas laisser un compte orphelin
            keycloak.deleteUser(keycloakId);
            throw e;
        }
    }

    public UserResponse getMe(String keycloakId) {
        return repository.findByKeycloakId(keycloakId)
                .map(UserResponse::from)
                .orElseThrow(() -> notFound());
    }

    public UserResponse getById(Long id) {
        return UserResponse.from(findOrThrow(id));
    }

    public List<UserResponse> findAll(Role role) {
        List<UserProfile> users = (role == null) ? repository.findAll() : repository.findByRole(role);
        return users.stream().map(UserResponse::from).toList();
    }

    public UserResponse update(Long id, UpdateUserRequest r, Authentication auth) {
        UserProfile user = findOrThrow(id);

        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean owner = user.getKeycloakId().equals(auth.getName());
        if (!admin && !owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Vous ne pouvez modifier que votre propre profil");
        }

        user.setNom(r.nom());
        user.setPrenom(r.prenom());
        user.setTelephone(r.telephone());
        user.setDateNaissance(r.dateNaissance());
        user.setSpecialite(r.specialite());
        return UserResponse.from(repository.save(user));
    }

    public UserResponse setActif(Long id, boolean actif) {
        UserProfile user = findOrThrow(id);
        keycloak.setEnabled(user.getKeycloakId(), actif);
        user.setActif(actif);
        return UserResponse.from(repository.save(user));
    }

    public void delete(Long id) {
        UserProfile user = findOrThrow(id);
        keycloak.deleteUser(user.getKeycloakId());
        repository.delete(user);
    }

    private UserProfile findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound());
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable");
    }
}