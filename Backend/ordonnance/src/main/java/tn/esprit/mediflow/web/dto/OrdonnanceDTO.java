
package tn.esprit.mediflow.web.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import tn.esprit.mediflow.models.StatutOrdonnance;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdonnanceDTO {

    private Long idOrdonnance;

    private String code;

    private Long patientId;

    private Long medecinId;

    private LocalDate dateEmission;

    private LocalDate dateExpiration;

    private StatutOrdonnance statut;

    private LocalDateTime createdAt;

    private Long version;

    private List<LigneOrdonnanceDTO> lignes = new ArrayList<>();
}
