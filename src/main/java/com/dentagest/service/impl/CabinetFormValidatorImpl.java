package com.dentagest.service.impl;

import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.service.api.CabinetFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Règles de l'écran Cabinet.
 * Nom, adresse, téléphone et ICE sont obligatoires car ils apparaissent sur chaque PDF (CA-06).
 */
public class CabinetFormValidatorImpl implements CabinetFormValidator {

    /** L'ICE marocain comporte exactement 15 chiffres. */
    private static final String ICE = "[0-9]{15}";

    @Override
    public Map<String, String> valider(CabinetRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("formulaire", "Le formulaire est vide.");
            return erreurs;
        }
        ReglesSaisie.obligatoire(erreurs, "nom", r.nom(), "Le nom du cabinet");
        ReglesSaisie.longueurMax(erreurs, "nom", r.nom(), 100, "Le nom du cabinet");
        ReglesSaisie.obligatoire(erreurs, "adresse", r.adresse(), "L'adresse");
        ReglesSaisie.longueurMax(erreurs, "adresse", r.adresse(), 150, "L'adresse");
        ReglesSaisie.telephoneObligatoire(erreurs, "telephone", r.telephone());
        if (!ReglesSaisie.estVide(r.email()) && !r.email().trim().matches(ReglesSaisie.EMAIL)) {
            erreurs.put("email", "Adresse email invalide.");
        }
        ReglesSaisie.longueurMax(erreurs, "email", r.email(), 100, "L'email");
        ReglesSaisie.obligatoire(erreurs, "ice", r.ice(), "L'ICE");
        if (!erreurs.containsKey("ice") && !ReglesSaisie.sansEspaces(r.ice().trim()).matches(ICE)) {
            erreurs.put("ice", "L'ICE doit contenir exactement 15 chiffres.");
        }
        return erreurs;
    }
}
