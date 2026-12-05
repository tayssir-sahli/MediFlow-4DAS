package com.mediflow.pharmacie.service.impl;

import com.mediflow.pharmacie.dto.request.DelivranceRequest;
import com.mediflow.pharmacie.dto.request.LigneDelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.request.StockUpdateRequest;
import com.mediflow.pharmacie.dto.response.DelivranceResponse;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.dto.response.StockResponse;
import com.mediflow.pharmacie.exception.ConflictException;
import com.mediflow.pharmacie.exception.ResourceNotFoundException;
import com.mediflow.pharmacie.mapper.PharmacieMapper;
import com.mediflow.pharmacie.model.Delivrance;
import com.mediflow.pharmacie.model.Medicament;
import com.mediflow.pharmacie.model.Stock;
import com.mediflow.pharmacie.model.enums.NiveauStock;
import com.mediflow.pharmacie.repository.DelivranceRepository;
import com.mediflow.pharmacie.repository.MedicamentRepository;
import com.mediflow.pharmacie.repository.StockRepository;
import com.mediflow.pharmacie.service.PharmacieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PharmacieServiceImpl implements PharmacieService {

    private static final Logger log = LoggerFactory.getLogger(PharmacieServiceImpl.class);

    private final MedicamentRepository medicamentRepository;
    private final StockRepository stockRepository;
    private final DelivranceRepository delivranceRepository;
    private final PharmacieMapper mapper;

    public PharmacieServiceImpl(MedicamentRepository medicamentRepository,
                                StockRepository stockRepository,
                                DelivranceRepository delivranceRepository,
                                PharmacieMapper mapper) {
        this.medicamentRepository = medicamentRepository;
        this.stockRepository = stockRepository;
        this.delivranceRepository = delivranceRepository;
        this.mapper = mapper;
    }

    // ---------- Catalogue
    @Override
    @Transactional(readOnly = true)
    public List<MedicamentResponse> listerMedicaments() {
        return medicamentRepository.findAll().stream().map(mapper::toMedicamentResponse).toList();
    }

    @Override
    @Transactional
    public MedicamentResponse creerMedicament(MedicamentRequest request) {
        if (medicamentRepository.existsByNomIgnoreCase(request.nom())) {
            throw new ConflictException("Ce medicament existe deja : " + request.nom());
        }
        Medicament saved = medicamentRepository.save(mapper.toMedicament(request));
        return mapper.toMedicamentResponse(saved);
    }

    // ---------- Stock
    @Override
    @Transactional(readOnly = true)
    public List<StockResponse> consulterStock(Long pharmacieId) {
        return stockRepository.findByPharmacieId(pharmacieId).stream().map(mapper::toStockResponse).toList();
    }

    @Override
    @Transactional
    public StockResponse mettreAJourStock(Long pharmacieId, Long medicamentId, StockUpdateRequest request) {
        Medicament medicament = medicamentRepository.findById(medicamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicament introuvable : " + medicamentId));

        Stock stock = stockRepository.findByPharmacieIdAndMedicamentId(pharmacieId, medicamentId)
                .orElseGet(() -> {
                    Stock nouveau = new Stock();
                    nouveau.setPharmacieId(pharmacieId);
                    nouveau.setMedicament(medicament);
                    return nouveau;
                });

        stock.setQuantite(request.quantite());
        if (request.seuilAlerte() != null) {
            stock.setSeuilAlerte(request.seuilAlerte());
        }
        Stock saved = stockRepository.save(stock);
        if (saved.niveau() != NiveauStock.NORMAL) {
            // TODO (iteration 2) : publier l'evenement Kafka stock.faible
            log.warn("[stock.faible] pharmacie={} medicament={} quantite={}",
                    pharmacieId, medicament.getNom(), saved.getQuantite());
        }
        return mapper.toStockResponse(saved);
    }

    // ---------- Delivrance
    @Override
    @Transactional
    public DelivranceResponse delivrer(DelivranceRequest request) {
        // TODO (iteration 2) : Feign vers Ordonnances -> verifier le code, recuperer les lignes,
        //                      puis mettre a jour le statut de l'ordonnance apres delivrance
        if (delivranceRepository.existsByOrdonnanceCode(request.ordonnanceCode())) {
            throw new ConflictException("Ordonnance deja delivree : " + request.ordonnanceCode());
        }

        Delivrance delivrance = new Delivrance();
        delivrance.setPharmacieId(request.pharmacieId());
        delivrance.setOrdonnanceCode(request.ordonnanceCode());
        List<String> alertes = new ArrayList<>();

        for (LigneDelivranceRequest ligne : request.lignes()) {
            Stock stock = stockRepository.findForUpdate(request.pharmacieId(), ligne.medicamentId())
                    .orElseThrow(() -> new ConflictException("Medicament " + ligne.medicamentId()
                            + " absent du stock de la pharmacie " + request.pharmacieId()));

            if (stock.getQuantite() < ligne.quantite()) {
                throw new ConflictException("Stock insuffisant pour " + stock.getMedicament().getNom()
                        + " (disponible : " + stock.getQuantite() + ", demande : " + ligne.quantite() + ")");
            }
            stock.setQuantite(stock.getQuantite() - ligne.quantite());
            delivrance.getLignes().add(mapper.toLigne(ligne));

            if (stock.niveau() != NiveauStock.NORMAL) {
                alertes.add(stock.getMedicament().getNom() + " (reste " + stock.getQuantite() + ")");
                // TODO (iteration 2) : publier stock.faible sur Kafka
                log.warn("[stock.faible] pharmacie={} medicament={} quantite={}",
                        request.pharmacieId(), stock.getMedicament().getNom(), stock.getQuantite());
            }
        }

        Delivrance saved = delivranceRepository.save(delivrance);
        // TODO (iteration 2) : publier medicament.delivre sur Kafka
        return mapper.toDelivranceResponse(saved, alertes);
    }
}
