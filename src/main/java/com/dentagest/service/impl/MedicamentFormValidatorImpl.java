package com.dentagest.service.impl;

import com.dentagest.dto.catalogue.MedicamentRequest;
import com.dentagest.service.api.MedicamentFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Règles de saisie d'un médicament : nom obligatoire, forme et dosage facultatifs (BF-21). */
public class MedicamentFormValidatorImpl implements MedicamentFormValidator {

    @Override
    public Map<String, String> valider(MedicamentRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("nom", "Formulaire vide.");
            return erreurs;
        }
        ReglesSaisie.obligatoire(erreurs, "nom", r.nom(), "Le nom du médicament");
        ReglesSaisie.longueurMax(erreurs, "nom", r.nom(), 100, "Le nom");
        ReglesSaisie.longueurMax(erreurs, "forme", r.forme(), 50, "La forme");
        ReglesSaisie.longueurMax(erreurs, "dosage", r.dosage(), 50, "Le dosage");
        return erreurs;
    }
}
