package com.mediflow.notification.service.impl;

import com.mediflow.notification.dto.response.RappelResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.mapper.GestionMapper;
import com.mediflow.notification.model.RappelPlanifie;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.repository.RappelPlanifieRepository;
import com.mediflow.notification.service.EnvoiService;
import com.mediflow.notification.service.RappelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RappelServiceImpl implements RappelService {

    private static final DateTimeFormatter FORMAT_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    private final RappelPlanifieRepository repository;
    private final EnvoiService envoiService;
    private final GestionMapper mapper;

    @Override
    public int envoyerRappelsDuLendemain(LocalDate aujourdhui) {
        LocalDate demain = aujourdhui.plusDays(1);
        List<RappelPlanifie> rappels = repository.findByEnvoyeFalseAndDateHeureGreaterThanEqualAndDateHeureLessThan(
                demain.atStartOfDay(), demain.plusDays(1).atStartOfDay());

        for (RappelPlanifie rappel : rappels) {
            envoiService.notifier(rappel.getPatientId(), TypeNotification.RAPPEL_RDV, "Rappel de rendez-vous",
                    "N'oubliez pas votre rendez-vous demain à " + rappel.getDateHeure().format(FORMAT_HEURE) + ".");
            rappel.setEnvoye(true);
            repository.save(rappel);
        }
        log.info("{} rappel(s) de rendez-vous envoyé(s) pour le {}", rappels.size(), demain);
        return rappels.size();
    }

    @Override
    public List<RappelResponse> getRappels(Boolean envoye) {
        List<RappelPlanifie> rappels = envoye == null
                ? repository.findAll(Sort.by("dateHeure"))
                : repository.findByEnvoyeOrderByDateHeureAsc(envoye);
        return mapper.toRappelResponses(rappels);
    }

    @Override
    public RappelResponse getRappel(String id) {
        return mapper.toResponse(trouver(id));
    }

    @Override
    public void supprimer(String id) {
        repository.delete(trouver(id));
    }

    private RappelPlanifie trouver(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rappel introuvable : " + id));
    }
}
