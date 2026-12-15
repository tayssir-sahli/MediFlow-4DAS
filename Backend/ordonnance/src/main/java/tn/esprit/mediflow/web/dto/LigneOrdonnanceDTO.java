
package tn.esprit.mediflow.web.dto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LigneOrdonnanceDTO {

    private Long idLigneOrdonnance;

    private Long ordonnanceId;

    private Long medicamentId;

    private String medicamentNom;

    private Integer quantite;

    private String posologie;

    private Integer duree;
}
