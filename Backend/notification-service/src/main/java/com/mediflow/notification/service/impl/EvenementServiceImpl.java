package com.mediflow.notification.service.impl;

import com.mediflow.notification.event.FactureEvent;
import com.mediflow.notification.event.MedicamentDelivreEvent;
import com.mediflow.notification.event.OrdonnanceEmiseEvent;
import com.mediflow.notification.event.RdvEvent;
import com.mediflow.notification.event.StockFaibleEvent;
import com.mediflow.notification.event.Topics;
import com.mediflow.notification.event.UserRegisteredEvent;
import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.EvenementTraite;
import com.mediflow.notification.model.RappelPlanifie;
import com.mediflow.notification.model.enums.Role;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.model.enums.TypeStatistique;
import com.mediflow.notification.repository.DestinataireRepository;
import com.mediflow.notification.repository.EvenementTraiteRepository;
import com.mediflow.notification.repository.RappelPlanifieRepository;
import com.mediflow.notification.service.EnvoiService;
import com.mediflow.notification.service.EvenementService;
import com.mediflow.notification.service.StatistiqueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvenementServiceImpl implements EvenementService {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    private final EnvoiService envoiService;
    private final StatistiqueService statistiqueService;
    private final DestinataireRepository destinataireRepository;
    private final RappelPlanifieRepository rappelRepository;
    private final EvenementTraiteRepository evenementTraiteRepository;
    private final Clock clock;

    // ---------- Utilisateurs ----------

    @Override
    public void traiterUserRegistered(UserRegisteredEvent event) {
        if (incomplet(Topics.USER_REGISTERED, event.userId())) {
            return;
        }
        traiterUneSeuleFois(Topics.USER_REGISTERED + ":" + event.userId(), () -> {
            destinataireRepository.save(Destinataire.builder()
                    .userId(event.userId()).email(event.email()).nom(event.nom()).role(event.role())
                    .build());
            envoiService.notifier(event.userId(), TypeNotification.INSCRIPTION, "Bienvenue sur MediFlow",
                    "Bonjour " + Objects.requireNonNullElse(event.nom(), "") + ", votre compte a bien été créé.");
        });
    }

    // ---------- Rendez-vous ----------

    @Override
    public void traiterRdvCree(RdvEvent event) {
        if (incomplet(Topics.RDV_CREE, event.rdvId(), event.patientId(), event.medecinId())) {
            return;
        }
        traiterUneSeuleFois(Topics.RDV_CREE + ":" + event.rdvId(), () -> {
            String quand = formater(event.dateHeure());
            envoiService.notifier(event.patientId(), TypeNotification.RDV_CONFIRME, "Rendez-vous confirmé",
                    "Votre rendez-vous du " + quand + " est confirmé.");
            envoiService.notifier(event.medecinId(), TypeNotification.RDV_CONFIRME, "Nouveau rendez-vous",
                    "Un patient a réservé un rendez-vous le " + quand + ".");

            if (event.dateHeure() != null && !rappelRepository.existsByRdvId(event.rdvId())) {
                rappelRepository.save(RappelPlanifie.builder()
                        .rdvId(event.rdvId()).patientId(event.patientId()).dateHeure(event.dateHeure())
                        .envoye(false)
                        .build());
            }

            String jour = (event.dateHeure() != null ? event.dateHeure().toLocalDate() : LocalDate.now(clock))
                    .toString();
            statistiqueService.incrementer(TypeStatistique.RDV_PAR_JOUR, StatistiqueService.CLE_GLOBALE, jour);
            statistiqueService.incrementer(TypeStatistique.RDV_PAR_JOUR,
                    StatistiqueService.cleMedecin(event.medecinId()), jour);
        });
    }

    @Override
    public void traiterRdvAnnule(RdvEvent event) {
        if (incomplet(Topics.RDV_ANNULE, event.rdvId(), event.patientId(), event.medecinId())) {
            return;
        }
        traiterUneSeuleFois(Topics.RDV_ANNULE + ":" + event.rdvId(), () -> {
            rappelRepository.deleteByRdvId(event.rdvId());

            String message = "Le rendez-vous du " + formater(event.dateHeure()) + " a été annulé"
                    + (event.motif() == null || event.motif().isBlank() ? "." : " : " + event.motif() + ".");
            // On prévient l'autre personne ; si l'auteur est inconnu (admin...), les deux
            if (!event.patientId().equals(event.annulePar())) {
                envoiService.notifier(event.patientId(), TypeNotification.RDV_ANNULE, "Rendez-vous annulé", message);
            }
            if (!event.medecinId().equals(event.annulePar())) {
                envoiService.notifier(event.medecinId(), TypeNotification.RDV_ANNULE, "Rendez-vous annulé", message);
            }
        });
    }

    @Override
    public void traiterConsultationTerminee(RdvEvent event) {
        if (incomplet(Topics.CONSULTATION_TERMINEE, event.rdvId(), event.patientId())) {
            return;
        }
        traiterUneSeuleFois(Topics.CONSULTATION_TERMINEE + ":" + event.rdvId(), () ->
                envoiService.notifier(event.patientId(), TypeNotification.CONSULTATION_TERMINEE,
                        "Compte rendu disponible",
                        "Le compte rendu de votre consultation est disponible dans votre dossier médical."));
    }

    // ---------- Ordonnances ----------

    @Override
    public void traiterOrdonnanceEmise(OrdonnanceEmiseEvent event) {
        if (incomplet(Topics.ORDONNANCE_EMISE, event.ordonnanceId(), event.patientId())) {
            return;
        }
        traiterUneSeuleFois(Topics.ORDONNANCE_EMISE + ":" + event.ordonnanceId(), () -> {
            envoiService.notifier(event.patientId(), TypeNotification.ORDONNANCE_EMISE, "Nouvelle ordonnance",
                    "Votre ordonnance " + event.code() + " est disponible. "
                            + "Présentez ce code (ou son QR code) à votre pharmacie.");

            String mois = YearMonth.now(clock).toString();
            statistiqueService.incrementer(TypeStatistique.ORDONNANCES_EMISES, StatistiqueService.CLE_GLOBALE, mois);
            if (event.medecinId() != null) {
                statistiqueService.incrementer(TypeStatistique.ORDONNANCES_EMISES,
                        StatistiqueService.cleMedecin(event.medecinId()), mois);
            }
        });
    }

    // ---------- Pharmacie ----------

    @Override
    public void traiterMedicamentDelivre(MedicamentDelivreEvent event) {
        if (incomplet(Topics.MEDICAMENT_DELIVRE, event.delivranceId(), event.patientId())) {
            return;
        }
        traiterUneSeuleFois(Topics.MEDICAMENT_DELIVRE + ":" + event.delivranceId(), () -> {
            envoiService.notifier(event.patientId(), TypeNotification.MEDICAMENT_DELIVRE, "Médicaments délivrés",
                    "Les médicaments de votre ordonnance " + event.codeOrdonnance() + " vous ont été délivrés.");
            statistiqueService.incrementer(TypeStatistique.MEDICAMENTS_DELIVRES, StatistiqueService.CLE_GLOBALE,
                    YearMonth.now(clock).toString());
        });
    }

    @Override
    public void traiterStockFaible(StockFaibleEvent event) {
        if (incomplet(Topics.STOCK_FAIBLE, event.stockId())) {
            return;
        }
        // Une alerte par stock, par quantité et par jour : une nouvelle baisse donne une nouvelle alerte
        String cle = Topics.STOCK_FAIBLE + ":" + event.stockId() + ":" + event.quantite() + ":" + LocalDate.now(clock);
        traiterUneSeuleFois(cle, () -> {
            String message = event.medicament() + " : il reste " + event.quantite()
                    + " unité(s), sous le seuil de " + event.seuilMinimum()
                    + " (pharmacie " + event.pharmacieId() + ").";

            // Le pharmacien concerné et tous les administrateurs, chacun une seule fois
            Set<Long> destinataires = new LinkedHashSet<>();
            Stream.ofNullable(event.pharmacienId()).forEach(destinataires::add);
            destinataireRepository.findByRole(Role.ADMIN).forEach(admin -> destinataires.add(admin.getUserId()));
            destinataires.forEach(userId ->
                    envoiService.notifier(userId, TypeNotification.STOCK_FAIBLE, "Stock faible", message));

            statistiqueService.incrementer(TypeStatistique.ALERTES_STOCK, StatistiqueService.CLE_GLOBALE,
                    YearMonth.now(clock).toString());
        });
    }

    // ---------- Facturation ----------

    @Override
    public void traiterFactureCreee(FactureEvent event) {
        if (incomplet(Topics.FACTURE_CREEE, event.factureId(), event.patientId())) {
            return;
        }
        traiterUneSeuleFois(Topics.FACTURE_CREEE + ":" + event.factureId(), () ->
                envoiService.notifier(event.patientId(), TypeNotification.FACTURE_CREEE, "Nouvelle facture",
                        "La facture " + event.numero() + " d'un montant de " + event.montant()
                                + " DT est disponible."));
    }

    @Override
    public void traiterPaiementConfirme(FactureEvent event) {
        if (incomplet(Topics.PAIEMENT_CONFIRME, event.factureId(), event.patientId())) {
            return;
        }
        traiterUneSeuleFois(Topics.PAIEMENT_CONFIRME + ":" + event.factureId(), () ->
                envoiService.notifier(event.patientId(), TypeNotification.PAIEMENT_CONFIRME, "Paiement confirmé",
                        "Le paiement de la facture " + event.numero() + " est confirmé. Merci."));
    }

    // ---------- Outils ----------

    /**
     * Exécute le traitement si l'événement n'a jamais été traité (idempotence).
     * En cas d'erreur, la trace est retirée pour que Kafka puisse retenter l'événement.
     */
    private void traiterUneSeuleFois(String cle, Runnable traitement) {
        try {
            evenementTraiteRepository.insert(new EvenementTraite(cle, LocalDateTime.now(clock)));
        } catch (DuplicateKeyException dejaTraite) {
            log.info("Événement {} déjà traité, ignoré", cle);
            return;
        }
        try {
            traitement.run();
        } catch (RuntimeException erreur) {
            evenementTraiteRepository.deleteById(cle);
            throw erreur;
        }
    }

    private boolean incomplet(String topic, Object... champsObligatoires) {
        boolean incomplet = Stream.of(champsObligatoires).anyMatch(Objects::isNull);
        if (incomplet) {
            log.warn("Événement {} incomplet ignoré : un identifiant obligatoire est absent", topic);
        }
        return incomplet;
    }

    private static String formater(LocalDateTime dateHeure) {
        return dateHeure == null ? "(date non précisée)" : dateHeure.format(FORMAT_DATE);
    }
}
