package com.mediflow.pharmacie.mapper;

import com.mediflow.pharmacie.dto.request.LigneDelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.response.DelivranceResponse;
import com.mediflow.pharmacie.dto.response.LigneDelivranceResponse;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.dto.response.StockResponse;
import com.mediflow.pharmacie.model.Delivrance;
import com.mediflow.pharmacie.model.LigneDelivrance;
import com.mediflow.pharmacie.model.Medicament;
import com.mediflow.pharmacie.model.Stock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/** MapStruct genere l'implementation au moment de la compilation. */
@Mapper(componentModel = "spring")
public interface PharmacieMapper {

    @Mapping(target = "id", ignore = true)
    Medicament toMedicament(MedicamentRequest request);

    MedicamentResponse toMedicamentResponse(Medicament medicament);

    @Mapping(source = "medicament.id", target = "medicamentId")
    @Mapping(source = "medicament.nom", target = "nom")
    @Mapping(target = "niveau", expression = "java(stock.niveau())")
    StockResponse toStockResponse(Stock stock);

    LigneDelivrance toLigne(LigneDelivranceRequest request);

    LigneDelivranceResponse toLigneResponse(LigneDelivrance ligne);

    @Mapping(source = "delivrance.id", target = "id")
    DelivranceResponse toDelivranceResponse(Delivrance delivrance, List<String> alertesStockFaible);
}
