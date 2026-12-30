package com.mediflow.pharmacie.dto.request;

import com.mediflow.pharmacie.model.enums.FormeMedicament;
import jakarta.validation.constraints.NotBlank;

public record MedicamentRequest(
        @NotBlank String nom,
        String dosage,
        FormeMedicament forme,
        String description) {
}
