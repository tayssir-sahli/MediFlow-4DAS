
package tn.esprit.mediflow.web.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LigneOrdonnanceDTO {
    @NotNull(message = "Choisissez un médicament dans le catalogue de la pharmacie (medicamentId)")
    @Schema(description = "Identifiant du médicament dans le catalogue Pharmacie", example = "1")
    private Long medicamentId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY,
            description = "Rempli automatiquement à partir du catalogue Pharmacie")
    private String medicamentNom;

    private Long idLigneOrdonnance;

    private Long ordonnanceId;

    private Integer quantite;

    private String posologie;

    private Integer duree;
}
