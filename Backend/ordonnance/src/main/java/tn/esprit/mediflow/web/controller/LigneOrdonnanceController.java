package tn.esprit.mediflow.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.mediflow.client.MedicamentDTO;
import tn.esprit.mediflow.service.LigneOrdonnanceService;
import tn.esprit.mediflow.web.dto.LigneOrdonnanceDTO;

import java.util.List;

@RestController
@RequestMapping("/ordonnances/lignes-ordonnance")
@RequiredArgsConstructor
@Tag(
        name = "Lignes d'ordonnance",
        description = "Gestion des médicaments prescrits dans une ordonnance (médicament, quantité, posologie, durée). "
                + "Les lignes ne sont modifiables que tant que l'ordonnance est au statut BROUILLON."
)
public class LigneOrdonnanceController {

    private final LigneOrdonnanceService ligneService;

    @GetMapping
    @Operation(
            summary = "Afficher toutes les lignes",
            description = "Retourne toutes les lignes de toutes les ordonnances."
    )
    @ApiResponse(responseCode = "200", description = "Liste des lignes récupérée avec succès")
    public List<LigneOrdonnanceDTO> getAll() {
        return ligneService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Afficher une ligne par ID",
            description = "Retourne une ligne d'ordonnance à partir de son identifiant."
    )

            @ApiResponse(responseCode = "200", description = "Ligne trouvée")
            @ApiResponse(responseCode = "404", description = "Aucune ligne avec cet identifiant")

    public LigneOrdonnanceDTO getById(
            @Parameter(description = "Identifiant de la ligne", example = "1", required = true)
            @PathVariable Long id) {
        return ligneService.getById(id);
    }

    @GetMapping("/ordonnance/{ordonnanceId}")
    @Operation(
            summary = "Afficher les lignes d'une ordonnance",
            description = "Retourne la liste des médicaments prescrits dans l'ordonnance indiquée."
    )

            @ApiResponse(responseCode = "200", description = "Lignes de l'ordonnance récupérées")
            @ApiResponse(responseCode = "404", description = "Ordonnance introuvable")

    public List<LigneOrdonnanceDTO> getByOrdonnance(
            @Parameter(description = "Identifiant de l'ordonnance", example = "1", required = true)
            @PathVariable Long ordonnanceId) {
        return ligneService.getByOrdonnance(ordonnanceId);
    }

    @PostMapping
    @Operation(
            summary = "Ajouter une ligne",
            description = "Ajoute un médicament à une ordonnance. L'ordonnance doit exister et être au statut BROUILLON. "
                    + "L'identifiant de la ligne est généré automatiquement : ne pas le renseigner."
    )

            @ApiResponse(responseCode = "200", description = "Ligne ajoutée, retournée avec son identifiant")
            @ApiResponse(responseCode = "400", description = "Données invalides ou manquantes")
            @ApiResponse(responseCode = "404", description = "Ordonnance introuvable")
            @ApiResponse(responseCode = "409", description = "Ordonnance non modifiable : son statut n'est pas BROUILLON")

    public LigneOrdonnanceDTO ajouter(@RequestBody LigneOrdonnanceDTO dto) {
        return ligneService.ajouter(dto);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Modifier une ligne",
            description = "Met à jour une ligne existante (médicament, quantité, posologie, durée). "
                    + "L'ordonnance de la ligne doit être au statut BROUILLON."
    )

            @ApiResponse(responseCode = "200", description = "Ligne modifiée")
            @ApiResponse(responseCode = "400", description = "Données invalides")
            @ApiResponse(responseCode = "404", description = "Ligne ou ordonnance introuvable")
            @ApiResponse(responseCode = "409", description = "Ordonnance non modifiable : son statut n'est pas BROUILLON")

    public LigneOrdonnanceDTO modifier(
            @Parameter(description = "Identifiant de la ligne à modifier", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody LigneOrdonnanceDTO dto) {
        return ligneService.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Supprimer une ligne",
            description = "Retire définitivement un médicament d'une ordonnance. "
                    + "L'ordonnance de la ligne doit être au statut BROUILLON."
    )

            @ApiResponse(responseCode = "200", description = "Ligne supprimée")
            @ApiResponse(responseCode = "404", description = "Aucune ligne avec cet identifiant")
            @ApiResponse(responseCode = "409", description = "Ordonnance non modifiable : son statut n'est pas BROUILLON")

    public void supprimer(
            @Parameter(description = "Identifiant de la ligne à supprimer", example = "1", required = true)
            @PathVariable Long id) {
        ligneService.supprimer(id);
    }


    @GetMapping("/medicaments")
    @Operation(
            summary = "Lister les médicaments disponibles (catalogue Pharmacie)",
            description = "Interroge le service Pharmacie en temps réel. L'identifiant (id) d'un médicament est à "
                    + "renseigner dans medicamentId lors de l'ajout d'une ligne ; son nom est rempli automatiquement."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Catalogue récupéré"),
            @ApiResponse(responseCode = "503", description = "Service Pharmacie indisponible")
    })
    public List<MedicamentDTO> getMedicaments(
            @Parameter(description = "Filtre sur le nom (sans tenir compte des accents)", example = "para")
            @RequestParam(required = false) String nom) {
        return ligneService.getMedicamentsDisponibles(nom);
    }
}