package com.dentagest.service.impl;

import com.dentagest.dto.catalogue.ActRequest;
import com.dentagest.service.api.ActFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Règles de saisie d'un acte : nom obligatoire, prix de base strictement positif (CA-18). */
public class ActFormValidatorImpl implements ActFormValidator {

    @Override
    public Map<String, String> valider(ActRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("nom", "Formulaire vide.");
            return erreurs;
        }
        if (ReglesSaisie.estVide(r.nom())) {
            erreurs.put("nom", "Le nom de l'acte est obligatoire.");
        } else if (r.nom().trim().length() > 100) {
            erreurs.put("nom", "Le nom ne doit pas dépasser 100 caractères.");
        }
        if (r.prixBase() == null) {
            erreurs.put("prixBase", "Le prix de base est obligatoire.");
        } else if (r.prixBase().signum() <= 0) {
            erreurs.put("prixBase", "Le prix de base doit être strictement positif.");
        }
        return erreurs;
    }
}