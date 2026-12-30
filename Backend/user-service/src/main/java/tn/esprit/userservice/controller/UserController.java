
package tn.esprit.userservice.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import tn.esprit.userservice.dto.RegisterRequest;
import tn.esprit.userservice.dto.UpdateUserRequest;
import tn.esprit.userservice.dto.UserResponse;
import tn.esprit.userservice.entity.Role;
import tn.esprit.userservice.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs")
public class UserController {

    private final UserService userService;

    // PUBLIC : inscription d'un patient, sans JWT
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    // ADMIN : créer un compte de n'importe quel rôle
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody RegisterRequest request) {
        return userService.createUser(request);
    }

    // Profil de l'utilisateur connecté
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public UserResponse me(Authentication auth) {
        return userService.getMe(auth.getName());
    }

    // Liste des médecins
    @GetMapping("/medecins")
    @SecurityRequirement(name = "bearerAuth")
    public List<UserResponse> medecins() {
        return userService.findAll(Role.MEDECIN);
    }

    // ADMIN : liste des utilisateurs
    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> list(@RequestParam(required = false) Role role) {
        return userService.findAll(role);
    }

    // Consulter un utilisateur
    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    // Modifier un profil
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public UserResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication auth) {
        return userService.update(id, request, auth);
    }

    // ADMIN : activer un compte
    @PatchMapping("/{id}/activer")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse activer(@PathVariable Long id) {
        return userService.setActif(id, true);
    }

    // ADMIN : désactiver un compte
    @PatchMapping("/{id}/desactiver")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse desactiver(@PathVariable Long id) {
        return userService.setActif(id, false);
    }

    // ADMIN : supprimer un compte
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
