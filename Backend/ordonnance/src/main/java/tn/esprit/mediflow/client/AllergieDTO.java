package tn.esprit.mediflow.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AllergieDTO(String substance, String gravite) {
}
