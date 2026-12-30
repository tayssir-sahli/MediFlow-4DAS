package com.mediflow.rendezvous.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TerminerConsultationRequest(
        @NotBlank(message = "Le diagnostic est obligatoire")
        @Size(max = 300, message = "Le diagnostic ne doit pas dépasser 300 caractères")
        String diagnostic,

        @Size(max = 5000, message = "Le compte rendu ne doit pas dépasser 5000 caractères")
        String compteRendu) {
}
