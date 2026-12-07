package tn.esprit.userservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.userservice.dto.RegisterRequest;

import java.util.List;
import java.util.Map;

@Service
public class KeycloakAdminService {

    @Value("${keycloak.server-url}")
    private String serverUrl;
    @Value("${keycloak.realm}")
    private String realm;
    @Value("${keycloak.client-id}")
    private String clientId;
    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private final RestClient rest = RestClient.create();

    private String adminUrl() {
        return serverUrl + "/admin/realms/" + realm;
    }

    /** Obtient un jeton pour le compte de service du client user-service. */
    private String getAdminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        Map<String, Object> response = rest.post()
                .uri(serverUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return (String) response.get("access_token");
    }

    /** Crée l'utilisateur dans Keycloak et retourne son identifiant (keycloakId). */
    public String createUser(RegisterRequest r) {
        Map<String, Object> body = Map.of(
                "username", r.username(),
                "email", r.email(),
                "firstName", r.prenom(),
                "lastName", r.nom(),
                "enabled", true,
                "emailVerified", true,
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", r.password(),
                        "temporary", false))
        );
        try {
            ResponseEntity<Void> response = rest.post()
                    .uri(adminUrl() + "/users")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + getAdminToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

            String location = response.getHeaders().getLocation().toString();
            return location.substring(location.lastIndexOf('/') + 1);
        } catch (HttpClientErrorException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un utilisateur avec ce username ou cet email existe déjà dans Keycloak");
        }
    }

    /** Attribue un rôle du realm (PATIENT, MEDECIN, ...) à l'utilisateur. */
    public void assignRealmRole(String keycloakId, String roleName) {
        String token = "Bearer " + getAdminToken();

        Map<String, Object> role = rest.get()
                .uri(adminUrl() + "/roles/" + roleName)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        rest.post()
                .uri(adminUrl() + "/users/" + keycloakId + "/role-mappings/realm")
                .header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    /** Active ou désactive le compte (l'utilisateur désactivé ne peut plus se connecter). */
    public void setEnabled(String keycloakId, boolean enabled) {
        rest.put()
                .uri(adminUrl() + "/users/" + keycloakId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getAdminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("enabled", enabled))
                .retrieve()
                .toBodilessEntity();
    }

    /** Supprime le compte Keycloak (utilisé aussi pour annuler une inscription ratée). */
    public void deleteUser(String keycloakId) {
        rest.delete()
                .uri(adminUrl() + "/users/" + keycloakId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getAdminToken())
                .retrieve()
                .toBodilessEntity();
    }
}
