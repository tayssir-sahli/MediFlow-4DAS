package tn.esprit.mediflow.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.mediflow.client.MedicamentDTO;
import tn.esprit.mediflow.client.PharmacieClient;

import java.text.Normalizer;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class MedicamentCatalogueService {

    private final PharmacieClient pharmacieClient;

    public MedicamentCatalogueService(PharmacieClient pharmacieClient) {
        this.pharmacieClient = pharmacieClient;
    }

    /** Catalogue de la pharmacie, filtré par nom si le filtre est renseigné. */
    public List<MedicamentDTO> getCatalogue(String filtreNom) {
        List<MedicamentDTO> catalogue = pharmacieClient.getCatalogue();
        if (filtreNom == null || filtreNom.isBlank()) {
            return catalogue;
        }
        String filtre = normaliser(filtreNom);
        return catalogue.stream()
                .filter(m -> normaliser(m.nom()).contains(filtre))
                .toList();
    }

    /** Un médicament : GET /pharmacie/medicaments/{id} (404 s'il n'existe pas, 503 si Pharmacie est arrêté). */
    public MedicamentDTO getMedicament(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "L'identifiant du médicament (medicamentId) est obligatoire : "
                            + "choisissez un médicament dans le catalogue de la pharmacie");
        }
        MedicamentDTO medicament = pharmacieClient.getMedicament(id);
        if (medicament == null || medicament.id() == null || medicament.nom() == null || medicament.nom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Réponse du service Pharmacie inattendue (vérifiez MedicamentDTO)");
        }
        return medicament;
    }

    /** Plusieurs médicaments : un appel par identifiant distinct. */
    public Map<Long, MedicamentDTO> resoudre(Collection<Long> ids) {
        Map<Long, MedicamentDTO> resultat = new HashMap<>();
        if (ids == null) {
            return resultat;
        }
        for (Long id : new HashSet<>(ids)) {
            resultat.put(id, getMedicament(id));
        }
        return resultat;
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