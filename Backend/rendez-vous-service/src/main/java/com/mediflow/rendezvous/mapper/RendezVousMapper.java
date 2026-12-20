package com.mediflow.rendezvous.mapper;

import com.mediflow.rendezvous.dto.request.DisponibiliteRequest;
import com.mediflow.rendezvous.dto.response.DisponibiliteResponse;
import com.mediflow.rendezvous.dto.response.RendezVousResponse;
import com.mediflow.rendezvous.model.Disponibilite;
import com.mediflow.rendezvous.model.RendezVous;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** MapStruct génère l'implémentation à la compilation. */
@Mapper(componentModel = "spring")
public interface RendezVousMapper {

    // --- Disponibilite ---

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "libre", constant = "true")
    @Mapping(target = "medecinId", ignore = true)   // set by service
    Disponibilite toDisponibilite(DisponibiliteRequest request);

    DisponibiliteResponse toDisponibiliteResponse(Disponibilite disponibilite);

    // --- RendezVous ---

    @Mapping(source = "disponibilite", target = "disponibilite")
    RendezVousResponse toRendezVousResponse(RendezVous rv);
}
