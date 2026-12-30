
package tn.esprit.mediflow.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;
import tn.esprit.mediflow.client.MedicamentDTO;
import tn.esprit.mediflow.models.StatutOrdonnance;
import tn.esprit.mediflow.web.dto.LigneOrdonnanceDTO;

import tn.esprit.mediflow.models.LigneOrdonnance;
import tn.esprit.mediflow.models.Ordonnance;

import tn.esprit.mediflow.mapper.IMapper;
import tn.esprit.mediflow.repository.LigneOrdonnanceRepository;
import tn.esprit.mediflow.repository.OrdonnanceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneOrdonnanceService {

    private final LigneOrdonnanceRepository ligneRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final IMapper mapper;
    private final AllergieService allergieService;
    private final MedicamentCatalogueService medicamentCatalogueService;

    public List<LigneOrdonnanceDTO> getAll() {

        return ligneRepository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public LigneOrdonnanceDTO getById(Long id) {

        LigneOrdonnance ligne = ligneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ligne introuvable"));

        return mapper.toDTO(ligne);
    }

    public List<LigneOrdonnanceDTO> getByOrdonnance(Long ordonnanceId) {

        return ligneRepository
                .findByOrdonnance_IdOrdonnance(ordonnanceId)
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public LigneOrdonnanceDTO ajouter(LigneOrdonnanceDTO dto) {

        // 1. Rechercher l'ordonnance
        Ordonnance ordonnance = ordonnanceRepository
                .findById(dto.getOrdonnanceId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Ordonnance introuvable"
                        )
                );

        // 2. Vérifier le statut
        if (ordonnance.getStatut() != StatutOrdonnance.BROUILLON) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Impossible d'ajouter une ligne : "
                            + "l'ordonnance doit être au statut BROUILLON"
            );
        }
        // Médicament choisi dans le catalogue Pharmacie (appel Feign)
        MedicamentDTO medicament = medicamentCatalogueService.getMedicament(dto.getMedicamentId());
        dto.setMedicamentNom(medicament.nom());

        allergieService.verifier(ordonnance.getPatientId(), List.of(medicament.nom()));

        // 3. Convertir le DTO en entité
        LigneOrdonnance ligne = mapper.toEntity(dto);

        // 4. Associer la ligne à l'ordonnance
        ligne.setOrdonnance(ordonnance);

        // 5. Enregistrer uniquement si le statut est BROUILLON
        LigneOrdonnance saved = ligneRepository.save(ligne);

        // 6. Retourner le DTO
        return mapper.toDTO(saved);
    }

    public LigneOrdonnanceDTO modifier(Long id, LigneOrdonnanceDTO dto) {

        LigneOrdonnance ligne = ligneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ligne introuvable"));

        if (dto.getMedicamentId() != null && !dto.getMedicamentId().equals(ligne.getMedicamentId())) {
            MedicamentDTO medicament = medicamentCatalogueService.getMedicament(dto.getMedicamentId());
            allergieService.verifier(ligne.getOrdonnance().getPatientId(), List.of(medicament.nom()));
            ligne.setMedicamentId(medicament.id());
            ligne.setMedicamentNom(medicament.nom());
        }
        ligne.setQuantite(dto.getQuantite());
        ligne.setPosologie(dto.getPosologie());
        ligne.setDuree(dto.getDuree());

        LigneOrdonnance updated = ligneRepository.save(ligne);

        return mapper.toDTO(updated);
    }
    public List<MedicamentDTO> getMedicamentsDisponibles(String nom) {
        return medicamentCatalogueService.getCatalogue(nom);
    }

    public void supprimer(Long id) {

        if (!ligneRepository.existsById(id)) {
            throw new RuntimeException("Ligne introuvable");
        }

        ligneRepository.deleteById(id);
    }
}
