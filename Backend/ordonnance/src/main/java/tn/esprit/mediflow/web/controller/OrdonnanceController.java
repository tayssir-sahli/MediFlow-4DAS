package tn.esprit.mediflow.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.mediflow.models.StatutOrdonnance;
import tn.esprit.mediflow.service.OrdonnanceService;
import tn.esprit.mediflow.web.dto.OrdonnanceDTO;

import java.util.List;

@RestController
@RequestMapping("/ordonnances")
@RequiredArgsConstructor
@Tag(
        name = "Ordonnances",
        description = "Gestion des ordonnances médicales : consultation, ajout, modification et suppression. "
                + "Une ordonnance est rédigée par un médecin pour un patient."
)
public class OrdonnanceController {

    private final OrdonnanceService ordonnanceService;

    @GetMapping
    @Operation(
            summary = "Afficher toutes les ordonnances",
            description = "Retourne la liste complète des ordonnances enregistrées. "
                    + "La liste est vide si aucune ordonnance n'existe."
    )
    @ApiResponse(responseCode = "200", description = "Liste des ordonnances récupérée avec succès")
    public List<OrdonnanceDTO> getAll() {
        return ordonnanceService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Afficher une ordonnance par ID",
            description = "Retourne les informations d'une ordonnance à partir de son identifiant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ordonnance trouvée"),
            @ApiResponse(responseCode = "404", description = "Aucune ordonnance avec cet identifiant")
    })
    public OrdonnanceDTO getById(
            @Parameter(description = "Identifiant de l'ordonnance", example = "1", required = true)
            @PathVariable Long id) {
        return ordonnanceService.getById(id);
    }

    @PostMapping
    @Operation(
            summary = "Ajouter une ordonnance",
            description = "Crée une nouvelle ordonnance à partir des données envoyées dans le corps de la requête. "
                    + "L'identifiant est généré automatiquement : ne pas le renseigner."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ordonnance créée, retournée avec son identifiant"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou manquantes")
    })
    public OrdonnanceDTO ajouter(@RequestBody OrdonnanceDTO dto) {
        return ordonnanceService.ajouter(dto);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Modifier une ordonnance",
            description = "Met à jour une ordonnance existante : les champs envoyés remplacent les anciennes valeurs."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ordonnance modifiée, retournée avec ses nouvelles valeurs"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Aucune ordonnance avec cet identifiant")
    })
    public OrdonnanceDTO modifier(
            @Parameter(description = "Identifiant de l'ordonnance à modifier", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody OrdonnanceDTO dto) {
        return ordonnanceService.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Supprimer une ordonnance",
            description = "Supprime définitivement l'ordonnance correspondant à l'identifiant. "
                    + "Cette action est irréversible."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ordonnance supprimée"),
            @ApiResponse(responseCode = "404", description = "Aucune ordonnance avec cet identifiant")
    })
    public void supprimer(
            @Parameter(description = "Identifiant de l'ordonnance à supprimer", example = "1", required = true)
            @PathVariable Long id) {
        ordonnanceService.supprimer(id);
    }
    @PatchMapping("/{id}/statut")
    @Operation(
            summary = "Modifier le statut d'une ordonnance",
            description = "Modifie uniquement le statut d'une ordonnance existante."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Ordonnance introuvable")
    })
    public OrdonnanceDTO modifierStatut(
            @Parameter(
                    description = "Identifiant de l'ordonnance",
                    example = "1",
                    required = true
            )
            @PathVariable Long id,

            @RequestParam StatutOrdonnance statut) {

        return ordonnanceService.modifierStatut(id, statut);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Retrouver une ordonnance par son code",
            description = "Utilisé par le service Pharmacie pour vérifier une ordonnance avant délivrance.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ordonnance trouvée"),
            @ApiResponse(responseCode = "404", description = "Aucune ordonnance avec ce code")
    })
    public OrdonnanceDTO getByCode(@PathVariable String code) {
        return ordonnanceService.getByCode(code);
    }
}