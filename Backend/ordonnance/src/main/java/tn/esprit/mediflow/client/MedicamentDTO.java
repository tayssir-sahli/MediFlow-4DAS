package tn.esprit.mediflow.client;


import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MedicamentDTO(
        @JsonAlias({"idMedicament", "medicamentId"}) Long id,
        @JsonAlias({"nomMedicament", "name", "libelle"}) String nom,
        String dosage,
        String forme,
        BigDecimal prix) {
}