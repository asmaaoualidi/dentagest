package com.dentagest.service.impl;

import com.dentagest.dto.certificat.CertificatRequest;
import com.dentagest.service.api.CertificatFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Règles de saisie d'un certificat : durée de repos >= 0 (CA-22), contenu obligatoire. */
public class CertificatFormValidatorImpl implements CertificatFormValidator {

    @Override
    public Map<String, String> valider(CertificatRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("contenu", "Formulaire vide.");
            return erreurs;
        }
        if (r.idConsultation() == null) {
            erreurs.put("idConsultation", "La consultation est obligatoire.");
        }
        if (r.dureeRepos() == null) {
            erreurs.put("dureeRepos", "La durée de repos est obligatoire (0 si aucun repos).");
        } else if (r.dureeRepos() < 0) {
            erreurs.put("dureeRepos", "La durée de repos ne peut pas être négative.");
        }
        ReglesSaisie.obligatoire(erreurs, "contenu", r.contenu(), "Le contenu du certificat");
        ReglesSaisie.longueurMax(erreurs, "contenu", r.contenu(), 500, "Le contenu");
        return erreurs;
    }
}
