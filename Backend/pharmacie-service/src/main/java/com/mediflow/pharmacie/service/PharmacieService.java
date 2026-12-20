package com.mediflow.pharmacie.service;

import com.mediflow.pharmacie.dto.request.DelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.request.StockUpdateRequest;
import com.mediflow.pharmacie.dto.response.DelivranceResponse;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.dto.response.StockResponse;

import java.util.List;

public interface PharmacieService {

    List<MedicamentResponse> listerMedicaments();

    MedicamentResponse creerMedicament(MedicamentRequest request);

    List<StockResponse> consulterStock(Long pharmacieId);

    StockResponse mettreAJourStock(Long pharmacieId, Long medicamentId, StockUpdateRequest request);

    DelivranceResponse delivrer(DelivranceRequest request);
    MedicamentResponse trouverMedicament(Long id);
}
