package com.dentagest.service.api;

import com.dentagest.dto.catalogue.MedicamentRequest;
import java.util.Map;

/** Vérifie la saisie d'un médicament. Renvoie les erreurs par champ (vide si tout est correct). */
public interface MedicamentFormValidator {
    Map<String, String> valider(MedicamentRequest requete);
}
