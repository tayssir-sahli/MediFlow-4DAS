package com.mediflow.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Nombre de notifications non lues (le chiffre affiché sur la cloche)")
public record CompteurResponse(@Schema(example = "3") long nonLues) {
}
