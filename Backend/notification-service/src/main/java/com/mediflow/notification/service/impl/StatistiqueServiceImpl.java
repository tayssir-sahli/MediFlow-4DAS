package com.mediflow.notification.service.impl;

import com.mediflow.notification.dto.response.StatistiqueDetailResponse;
import com.mediflow.notification.dto.response.StatistiqueResponse;
import com.mediflow.notification.mapper.GestionMapper;
import com.mediflow.notification.mapper.NotificationMapper;
import com.mediflow.notification.model.Statistique;
import com.mediflow.notification.model.enums.TypeStatistique;
import com.mediflow.notification.repository.StatistiqueRepository;
import com.mediflow.notification.service.StatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatistiqueServiceImpl implements StatistiqueService {

    private final StatistiqueRepository repository;
    private final MongoTemplate mongoTemplate;
    private final NotificationMapper mapper;
    private final GestionMapper gestionMapper;

    @Override
    public void incrementer(TypeStatistique type, String cle, String periode) {
        // Upsert atomique : crée le compteur à 1 ou ajoute 1, sans lecture préalable
        Query compteur = Query.query(Criteria.where("type").is(type)
                .and("cle").is(cle)
                .and("periode").is(periode));
        mongoTemplate.upsert(compteur, new Update().inc("valeur", 1), Statistique.class);
    }

    @Override
    public List<StatistiqueResponse> getStatistiquesAdmin() {
        return mapper.toStatistiqueResponses(repository.findByCleOrderByTypeAscPeriodeDesc(CLE_GLOBALE));
    }

    @Override
    public List<StatistiqueResponse> getStatistiquesMedecin(Long medecinId) {
        return mapper.toStatistiqueResponses(
                repository.findByCleOrderByTypeAscPeriodeDesc(StatistiqueService.cleMedecin(medecinId)));
    }

    @Override
    public List<StatistiqueDetailResponse> getToutesLesStatistiques(TypeStatistique type, String cle) {
        List<Statistique> statistiques = repository.findAll(Sort.by("type", "cle").and(Sort.by(Sort.Direction.DESC, "periode")))
                .stream()
                .filter(statistique -> type == null || statistique.getType() == type)
                .filter(statistique -> cle == null || cle.equals(statistique.getCle()))
                .toList();
        return gestionMapper.toStatistiqueDetailResponses(statistiques);
    }
}
