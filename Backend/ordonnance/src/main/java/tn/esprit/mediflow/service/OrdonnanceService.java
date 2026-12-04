
package tn.esprit.mediflow.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.mediflow.models.StatutOrdonnance;
import tn.esprit.mediflow.web.dto.OrdonnanceDTO;
import tn.esprit.mediflow.web.dto.LigneOrdonnanceDTO;

import tn.esprit.mediflow.models.Ordonnance;
import tn.esprit.mediflow.models.LigneOrdonnance;

import tn.esprit.mediflow.mapper.IMapper;
import tn.esprit.mediflow.repository.OrdonnanceRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrdonnanceService {

    private final OrdonnanceRepository ordonnanceRepository;
    private final IMapper mapper;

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

        Ordonnance ordonnance = mapper.toEntity(dto);

        ordonnance.setCreatedAt(LocalDateTime.now());

        if (ordonnance.getLignes() != null) {

            for (LigneOrdonnance ligne : ordonnance.getLignes()) {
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

    public OrdonnanceDTO modifierStatut(Long id, StatutOrdonnance nouveauStatut) {

        Ordonnance ordonnance = ordonnanceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ordonnance introuvable"));

        ordonnance.setStatut(nouveauStatut);

        Ordonnance updated = ordonnanceRepository.save(ordonnance);

        return mapper.toDTO(updated);
    }


}
