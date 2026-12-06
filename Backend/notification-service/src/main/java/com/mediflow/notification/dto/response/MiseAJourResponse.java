package com.mediflow.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Nombre de notifications modifiées")
public record MiseAJourResponse(@Schema(example = "3") long modifiees) {
}
