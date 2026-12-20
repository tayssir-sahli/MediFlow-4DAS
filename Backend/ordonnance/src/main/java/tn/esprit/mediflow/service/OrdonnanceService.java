
package tn.esprit.mediflow.service;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.mediflow.client.MedicamentDTO;
import tn.esprit.mediflow.event.OrdonnanceEmiseEvent;
import tn.esprit.mediflow.models.StatutOrdonnance;
import tn.esprit.mediflow.web.dto.OrdonnanceDTO;
import tn.esprit.mediflow.web.dto.LigneOrdonnanceDTO;

import tn.esprit.mediflow.models.Ordonnance;
import tn.esprit.mediflow.models.LigneOrdonnance;

import tn.esprit.mediflow.mapper.IMapper;
import tn.esprit.mediflow.repository.OrdonnanceRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class OrdonnanceService {

    private final OrdonnanceRepository ordonnanceRepository;
    private final IMapper mapper;
    private final AllergieService allergieService;
    private final MedicamentCatalogueService medicamentCatalogueService;
    private final ApplicationEventPublisher events;

    public List<OrdonnanceDTO> getAll() {

        return ordonnanceRepository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public OrdonnanceDTO getById(Long id) {

        Ordonnance ordonnance = ordonnanceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ordonnance introuvable"));

        return mapper.toDTO(ordonnance);
    }

    public OrdonnanceDTO ajouter(OrdonnanceDTO dto) {

        if (dto.getLignes() != null && !dto.getLignes().isEmpty()) {
            // 1. Médicaments choisis dans le catalogue Pharmacie (appel Feign)
            Map<Long, MedicamentDTO> catalogue = medicamentCatalogueService.resoudre(
                    dto.getLignes().stream().map(LigneOrdonnanceDTO::getMedicamentId).toList());
            dto.getLignes().forEach(l -> l.setMedicamentNom(catalogue.get(l.getMedicamentId()).nom()));

            // 1. Vérifier les allergies auprès du service Dossier (appel Feign)

            allergieService.verifier(dto.getPatientId(),
                    dto.getLignes().stream().map(LigneOrdonnanceDTO::getMedicamentNom).toList());
        }

        // 2. Créer l'ordonnance
        Ordonnance ordonnance = mapper.toEntity(dto);
        ordonnance.setIdOrdonnance(null);                    // nouvelle ordonnance : l'id est généré
        ordonnance.setStatut(StatutOrdonnance.BROUILLON);    // toujours brouillon à la création
        ordonnance.setCreatedAt(LocalDateTime.now());

        // 3. Associer les lignes
        if (ordonnance.getLignes() != null) {
            for (LigneOrdonnance ligne : ordonnance.getLignes()) {
                ligne.setIdLigneOrdonnance(null);            // nouvelle ligne : l'id est généré
                ligne.setOrdonnance(ordonnance);
            }
        }

        Ordonnance saved = ordonnanceRepository.save(ordonnance);
        return mapper.toDTO(saved);
    }

    public OrdonnanceDTO modifier(Long id, OrdonnanceDTO dto) {

        Ordonnance ordonnance = ordonnanceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ordonnance introuvable"));

        ordonnance.setCode(dto.getCode());
        ordonnance.setPatientId(dto.getPatientId());
        ordonnance.setMedecinId(dto.getMedecinId());
        ordonnance.setDateEmission(dto.getDateEmission());
        ordonnance.setDateExpiration(dto.getDateExpiration());
        ordonnance.setStatut(dto.getStatut());

        if (dto.getLignes() != null) {

            ordonnance.getLignes().clear();

            for (LigneOrdonnanceDTO ligneDTO : dto.getLignes()) {

                LigneOrdonnance ligne = mapper.toEntity(ligneDTO);

                ligne.setOrdonnance(ordonnance);

                ordonnance.getLignes().add(ligne);
            }
        }

        Ordonnance updated = ordonnanceRepository.save(ordonnance);

        return mapper.toDTO(updated);
    }

    public void supprimer(Long id) {

        if (!ordonnanceRepository.existsById(id)) {
            throw new RuntimeException("Ordonnance introuvable");
        }

        ordonnanceRepository.deleteById(id);
    }

    @Transactional
    public OrdonnanceDTO modifierStatut(Long id, StatutOrdonnance nouveauStatut) {

        Ordonnance ordonnance = ordonnanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ordonnance introuvable"));

        ordonnance.setStatut(nouveauStatut);

        boolean emission = nouveauStatut == StatutOrdonnance.EMISE;
        if (emission && ordonnance.getCode() == null) {
            ordonnance.setCode(genererCode());
        }

        Ordonnance updated = ordonnanceRepository.save(ordonnance);

        if (emission) {
            events.publishEvent(new OrdonnanceEmiseEvent(
                    updated.getIdOrdonnance(), updated.getCode(),
                    updated.getPatientId(), updated.getMedecinId()));
        }

        return mapper.toDTO(updated);
    }

    public OrdonnanceDTO getByCode(String code) {
        Ordonnance ordonnance = ordonnanceRepository.findByCode(code)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Ordonnance introuvable : " + code));
        return mapper.toDTO(ordonnance);
    }
    private String genererCode() {
        return "ORD-" + java.time.Year.now().getValue() + "-"
                + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

}
