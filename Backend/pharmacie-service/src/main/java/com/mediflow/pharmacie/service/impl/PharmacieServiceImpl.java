package com.mediflow.pharmacie.service.impl;

import com.mediflow.pharmacie.client.OrdonnanceClient;
import com.mediflow.pharmacie.client.dto.LigneOrdonnanceDto;
import com.mediflow.pharmacie.client.dto.OrdonnanceDto;
import com.mediflow.pharmacie.dto.request.DelivranceRequest;
import com.mediflow.pharmacie.dto.request.MedicamentRequest;
import com.mediflow.pharmacie.dto.request.StockUpdateRequest;
import com.mediflow.pharmacie.dto.response.DelivranceResponse;
import com.mediflow.pharmacie.dto.response.MedicamentResponse;
import com.mediflow.pharmacie.dto.response.StockResponse;
import com.mediflow.pharmacie.event.MedicamentDelivreEvent;
import com.mediflow.pharmacie.event.StockFaibleEvent;
import com.mediflow.pharmacie.exception.ConflictException;
import com.mediflow.pharmacie.exception.ResourceNotFoundException;
import com.mediflow.pharmacie.mapper.PharmacieMapper;
import com.mediflow.pharmacie.model.Delivrance;
import com.mediflow.pharmacie.model.LigneDelivrance;
import com.mediflow.pharmacie.model.Medicament;
import com.mediflow.pharmacie.model.Stock;
import com.mediflow.pharmacie.model.enums.NiveauStock;
import com.mediflow.pharmacie.repository.DelivranceRepository;
import com.mediflow.pharmacie.repository.MedicamentRepository;
import com.mediflow.pharmacie.repository.StockRepository;
import com.mediflow.pharmacie.service.PharmacieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PharmacieServiceImpl implements PharmacieService {

    private static final Logger log = LoggerFactory.getLogger(PharmacieServiceImpl.class);

    private static final String STATUT_EMISE = "EMISE";
    private static final String STATUT_DELIVREE = "DELIVREE";

    private final MedicamentRepository medicamentRepository;
    private final StockRepository stockRepository;
    private final DelivranceRepository delivranceRepository;
    private final OrdonnanceClient ordonnanceClient;
    private final ApplicationEventPublisher eventPublisher;
    private final PharmacieMapper mapper;

    public PharmacieServiceImpl(MedicamentRepository medicamentRepository,
                                StockRepository stockRepository,
                                DelivranceRepository delivranceRepository,
                                OrdonnanceClient ordonnanceClient,
                                ApplicationEventPublisher eventPublisher,
                                PharmacieMapper mapper) {
        this.medicamentRepository = medicamentRepository;
        this.stockRepository = stockRepository;
        this.delivranceRepository = delivranceRepository;
        this.ordonnanceClient = ordonnanceClient;
        this.eventPublisher = eventPublisher;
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
            signalerStockFaible(saved, request.pharmacienId());
        }
        return mapper.toStockResponse(saved);
    }

    // ---------- Delivrance
    @Override
    @Transactional
    public DelivranceResponse delivrer(DelivranceRequest request) {
        if (delivranceRepository.existsByOrdonnanceCode(request.ordonnanceCode())) {
            throw new ConflictException("Ordonnance deja delivree : " + request.ordonnanceCode());
        }

        // Appel synchrone (Feign) : on a besoin de l'ordonnance pour continuer
        OrdonnanceDto ordonnance = ordonnanceClient.getByCode(request.ordonnanceCode());
        verifierDelivrable(ordonnance);

        Delivrance delivrance = new Delivrance();
        delivrance.setPharmacieId(request.pharmacieId());
        delivrance.setOrdonnanceCode(request.ordonnanceCode());
        List<String> alertes = new ArrayList<>();

        for (LigneOrdonnanceDto ligne : ordonnance.lignes()) {
            Long medicamentId = resoudreMedicamentId(ligne);
            int quantite = ligne.quantite() == null ? 0 : ligne.quantite();

            Stock stock = stockRepository.findForUpdate(request.pharmacieId(), medicamentId)
                    .orElseThrow(() -> new ConflictException("Medicament " + ligne.medicamentNom()
                            + " absent du stock de la pharmacie " + request.pharmacieId()));

            if (stock.getQuantite() < quantite) {
                throw new ConflictException("Stock insuffisant pour " + stock.getMedicament().getNom()
                        + " (disponible : " + stock.getQuantite() + ", demande : " + quantite + ")");
            }
            stock.setQuantite(stock.getQuantite() - quantite);
            delivrance.getLignes().add(new LigneDelivrance(medicamentId, quantite));

            if (stock.niveau() != NiveauStock.NORMAL) {
                alertes.add(stock.getMedicament().getNom() + " (reste " + stock.getQuantite() + ")");
                signalerStockFaible(stock, request.pharmacienId());
            }
        }

        Delivrance saved = delivranceRepository.save(delivrance);

        // Si cet appel echoue, l'exception annule toute la transaction : le stock n'est pas decremente
        // et aucun evenement Kafka n'est envoye (ils partent apres la validation de la transaction)
        ordonnanceClient.updateStatut(ordonnance.idOrdonnance(), STATUT_DELIVREE);

        eventPublisher.publishEvent(new MedicamentDelivreEvent(
                saved.getId(), request.ordonnanceCode(), ordonnance.patientId(), request.pharmacieId()));

        return mapper.toDelivranceResponse(saved, alertes);
    }

    private void signalerStockFaible(Stock stock, Long pharmacienId) {
        Medicament medicament = stock.getMedicament();
        String nom = medicament.getNom();
        if (medicament.getDosage() != null && !medicament.getDosage().isBlank()) {
            nom = nom + " " + medicament.getDosage();
        }
        log.warn("[stock.faible] pharmacie={} medicament={} quantite={}",
                stock.getPharmacieId(), nom, stock.getQuantite());
        eventPublisher.publishEvent(new StockFaibleEvent(
                stock.getId(), stock.getPharmacieId(), pharmacienId, nom,
                stock.getQuantite(), stock.getSeuilAlerte()));
    }

    private void verifierDelivrable(OrdonnanceDto ordonnance) {
        if (STATUT_DELIVREE.equals(ordonnance.statut())) {
            throw new ConflictException("Cette ordonnance a deja ete delivree");
        }
        if (!STATUT_EMISE.equals(ordonnance.statut())) {
            throw new ConflictException("Ordonnance non delivrable (statut : " + ordonnance.statut() + ")");
        }
        if (ordonnance.dateExpiration() != null && ordonnance.dateExpiration().isBefore(LocalDate.now())) {
            throw new ConflictException("Ordonnance expiree depuis le " + ordonnance.dateExpiration());
        }
        if (ordonnance.lignes() == null || ordonnance.lignes().isEmpty()) {
            throw new ConflictException("Cette ordonnance ne contient aucun medicament");
        }
    }

    /** Utilise l'identifiant fourni par l'ordonnance, sinon cherche le medicament par son nom dans le catalogue. */
    private Long resoudreMedicamentId(LigneOrdonnanceDto ligne) {
        if (ligne.medicamentId() != null) {
            return ligne.medicamentId();
        }
        return medicamentRepository.findByNomIgnoreCase(ligne.medicamentNom())
                .map(Medicament::getId)
                .orElseThrow(() -> new ConflictException(
                        "Medicament inconnu dans le catalogue : " + ligne.medicamentNom()));
    }

    @Transactional(readOnly = true)
    public MedicamentResponse trouverMedicament(Long id) {
        Medicament medicament = medicamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medicament introuvable : " + id));
        return mapper.toMedicamentResponse(medicament);
    }
}