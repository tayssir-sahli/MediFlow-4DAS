package com.mediflow.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Accusé de publication d'un événement dans Kafka")
public record PublicationResponse(
        @Schema(example = "rdv.cree") String topic,
        @Schema(example = "0") int partition,
        @Schema(example = "17") long offset,
        @Schema(example = "{\"rdvId\":42,\"patientId\":12,\"medecinId\":5}") String message) {
}
