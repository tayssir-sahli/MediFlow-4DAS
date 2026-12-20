package com.mediflow.pharmacie.controller;

import com.mediflow.pharmacie.dto.request.DelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.request.StockUpdateRequest;
import com.mediflow.pharmacie.dto.response.DelivranceResponse;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.dto.response.StockResponse;
import com.mediflow.pharmacie.exception.ApiError;
import com.mediflow.pharmacie.service.PharmacieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Chemins relatifs au service : la Gateway expose /api/pharmacie/** et retire le prefixe /api.
 * TODO : @PreAuthorize (PHARMACIEN / ADMIN) quand Keycloak sera pret.
 */
@RestController
@RequestMapping("/pharmacie")
@Tag(name = "Pharmacie & Stock")
public class PharmacieController {

    private final PharmacieService service;

    public PharmacieController(PharmacieService service) {
        this.service = service;
    }

    @Operation(summary = "Catalogue des medicaments")
    @GetMapping("/medicaments")
    public List<MedicamentResponse> catalogue() {
        return service.listerMedicaments();
    }

    @Operation(summary = "Consulter un medicament du catalogue",
            description = "Retourne un medicament a partir de son identifiant. Appele par le service Ordonnances "
                    + "lors de la prescription.")
    @GetMapping("/medicaments/{id}")
    public MedicamentResponse medicament(@PathVariable Long id) {
        return service.trouverMedicament(id);
    }

    @Operation(summary = "Ajouter un medicament au catalogue (ADMIN)")
    @PostMapping("/medicaments")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicamentResponse creerMedicament(@Valid @RequestBody MedicamentRequest request) {
        return service.creerMedicament(request);
    }

    @Operation(summary = "Voir le stock d'une pharmacie")
    @GetMapping("/{pharmacieId}/stock")
    public List<StockResponse> stock(@PathVariable Long pharmacieId) {
        return service.consulterStock(pharmacieId);
    }

    @Operation(summary = "Mettre a jour la quantite d'un medicament")
    @PutMapping("/{pharmacieId}/stock/{medicamentId}")
    public StockResponse majStock(@PathVariable Long pharmacieId, @PathVariable Long medicamentId,
                                  @Valid @RequestBody StockUpdateRequest request) {
        return service.mettreAJourStock(pharmacieId, medicamentId, request);
    }


    @Operation(summary = "Délivrer une ordonnance",
            description = "Récupère l'ordonnance par son code auprès du service Ordonnances, vérifie qu'elle est "
                    + "délivrable (émise, non expirée, non déjà délivrée), retire les quantités du stock puis "
                    + "passe l'ordonnance à DELIVREE. Opération atomique : en cas d'échec, rien n'est retiré. "
                    + "La réponse signale les médicaments dont le stock devient faible.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ordonnance délivrée"),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ordonnance introuvable",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Stock insuffisant, ordonnance expirée ou déjà délivrée",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "503", description = "Service Ordonnances indisponible",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/delivrances")
    @ResponseStatus(HttpStatus.CREATED)
    public DelivranceResponse delivrer(@Valid @RequestBody DelivranceRequest request) {
        return service.delivrer(request);
    }
}
