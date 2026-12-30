package tn.esprit.mediflow.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.mediflow.client.AllergieDTO;
import tn.esprit.mediflow.client.DossierMedicalClient;

import java.text.Normalizer;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

@Service
public class AllergieService {

    private final DossierMedicalClient dossierMedicalClient;
    private final boolean actif;

    public AllergieService(DossierMedicalClient dossierMedicalClient,
                           @Value("${mediflow.verification-allergies.enabled:true}") boolean actif) {
        this.dossierMedicalClient = dossierMedicalClient;
        this.actif = actif;
    }

    public void verifier(Long patientId, Collection<String> medicaments) {
        if (!actif || patientId == null || medicaments == null || medicaments.isEmpty()) {
            return;
        }

        List<AllergieDTO> allergies = dossierMedicalClient.getAllergies(patientId);

        for (String medicament : medicaments) {
            String nomMedicament = normaliser(medicament);
            for (AllergieDTO allergie : allergies) {
                String substance = normaliser(allergie.substance());
                if (!substance.isEmpty() && nomMedicament.contains(substance)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Allergie détectée : le patient est allergique à « " + allergie.substance()
                                    + " » (gravité : " + allergie.gravite()
                                    + ") — médicament concerné : " + medicament);
                }
            }
        }
    }

    private static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
