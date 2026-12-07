package com.dentagest.service.impl;

import com.dentagest.dto.antecedent.AntecedentRequest;
import com.dentagest.service.api.AntecedentFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Règles du formulaire d'un antécédent (dictionnaire de données : nom VARCHAR(100), categorie VARCHAR(50)).
 * La règle qui demande la base (nom déjà présent dans la liste) est dans AntecedentServiceImpl.
 */
public class AntecedentFormValidatorImpl implements AntecedentFormValidator {

    @Override
    public Map<String, String> valider(AntecedentRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("formulaire", "Le formulaire est vide.");
            return erreurs;
        }
        ReglesSaisie.obligatoire(erreurs, "nom", r.nom(), "Le nom de l'antécédent");
        ReglesSaisie.longueurMax(erreurs, "nom", r.nom(), 100, "Le nom de l'antécédent");
        if (r.categorie() == null) {
            erreurs.put("categorie", "La catégorie est obligatoire.");
        }
        return erreurs;
    }
}
