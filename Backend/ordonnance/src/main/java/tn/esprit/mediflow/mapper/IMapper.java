
package tn.esprit.mediflow.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import tn.esprit.mediflow.models.Ordonnance;
import tn.esprit.mediflow.models.LigneOrdonnance;

import tn.esprit.mediflow.web.dto.OrdonnanceDTO;
import tn.esprit.mediflow.web.dto.LigneOrdonnanceDTO;

@Mapper(componentModel = "spring")
public interface IMapper {

    OrdonnanceDTO toDTO(Ordonnance ordonnance);

    Ordonnance toEntity(OrdonnanceDTO dto);

    @Mapping(
            source = "ordonnance.idOrdonnance",
            target = "ordonnanceId"
    )
    LigneOrdonnanceDTO toDTO(LigneOrdonnance ligne);

    @Mapping(target = "ordonnance", ignore = true)
    @Mapping(target = "idLigneOrdonnance", ignore = true)
    LigneOrdonnance toEntity(LigneOrdonnanceDTO dto);
}
