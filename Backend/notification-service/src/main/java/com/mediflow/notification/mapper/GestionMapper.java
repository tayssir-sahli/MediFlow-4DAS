package com.mediflow.notification.mapper;

import com.mediflow.notification.dto.request.DestinataireRequest;
import com.mediflow.notification.dto.response.DestinataireResponse;
import com.mediflow.notification.dto.response.EvenementTraiteResponse;
import com.mediflow.notification.dto.response.RappelResponse;
import com.mediflow.notification.dto.response.StatistiqueDetailResponse;
import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.EvenementTraite;
import com.mediflow.notification.model.RappelPlanifie;
import com.mediflow.notification.model.Statistique;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/** Conversions des entités consultables par l'API de gestion (destinataires, rappels, statistiques, événements). */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface GestionMapper {

    DestinataireResponse toResponse(Destinataire destinataire);

    List<DestinataireResponse> toDestinataireResponses(List<Destinataire> destinataires);

    @Mapping(target = "userId", source = "userId")
    Destinataire toEntity(Long userId, DestinataireRequest request);

    RappelResponse toResponse(RappelPlanifie rappel);

    List<RappelResponse> toRappelResponses(List<RappelPlanifie> rappels);

    StatistiqueDetailResponse toResponse(Statistique statistique);

    List<StatistiqueDetailResponse> toStatistiqueDetailResponses(List<Statistique> statistiques);

    EvenementTraiteResponse toResponse(EvenementTraite evenement);

    List<EvenementTraiteResponse> toEvenementResponses(List<EvenementTraite> evenements);
}
