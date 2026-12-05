package com.mediflow.pharmacie.dto.response;

import com.mediflow.pharmacie.model.enums.FormeMedicament;

public record MedicamentResponse(
        Long id,
        String nom,
        String dosage,
        FormeMedicament forme,
        String description) {
}
