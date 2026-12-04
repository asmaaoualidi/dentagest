package com.dentagest.service.impl;

import com.dentagest.domain.Sexe;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientUpdateRequest;
import com.dentagest.service.api.PatientFormValidator;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Règles du formulaire patient (CA-07).
 * Obligatoires : CIN, nom, prénom, date de naissance, sexe. Facultatifs : téléphone, adresse.
 */
public class PatientFormValidatorImpl implements PatientFormValidator {

    /** CIN marocain : 1 ou 2 lettres suivies de 1 à 6 chiffres (ex. AB123456, J45678). */
    private static final String CIN = "[A-Za-z]{1,2}[0-9]{1,6}";

    @Override
    public Map<String, String> valider(PatientCreateRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("formulaire", "Le formulaire est vide.");
            return erreurs;
        }
        validerChamps(erreurs, r.cin(), r.nom(), r.prenom(), r.dateNaissance(), r.sexe(),
                r.telephone(), r.adresse());
        return erreurs;
    }

    @Override
    public Map<String, String> valider(PatientUpdateRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("formulaire", "Le formulaire est vide.");
            return erreurs;
        }
        if (r.idPatient() == null) {
            erreurs.put("formulaire", "Aucun patient sélectionné.");
        }
        validerChamps(erreurs, r.cin(), r.nom(), r.prenom(), r.dateNaissance(), r.sexe(),
                r.telephone(), r.adresse());
        return erreurs;
    }

    private void validerChamps(Map<String, String> erreurs, String cin, String nom, String prenom,
                               LocalDate dateNaissance, Sexe sexe, String telephone, String adresse) {
        ReglesSaisie.obligatoire(erreurs, "cin", cin, "Le CIN");
        if (!erreurs.containsKey("cin") && !cin.trim().matches(CIN)) {
            erreurs.put("cin", "CIN invalide (1 ou 2 lettres puis des chiffres, ex. AB123456).");
        }
        ReglesSaisie.nomPropre(erreurs, "nom", nom, "Le nom");
        ReglesSaisie.nomPropre(erreurs, "prenom", prenom, "Le prénom");
        if (dateNaissance == null) {
            erreurs.put("dateNaissance", "La date de naissance est obligatoire (jj/mm/aaaa).");
        } else if (dateNaissance.isAfter(LocalDate.now())) {
            erreurs.put("dateNaissance", "La date de naissance ne peut pas être dans le futur.");
        } else if (dateNaissance.getYear() < 1900) {
            erreurs.put("dateNaissance", "La date de naissance est trop ancienne.");
        }
        if (sexe == null) {
            erreurs.put("sexe", "Le sexe est obligatoire.");
        }
        ReglesSaisie.telephoneFacultatif(erreurs, "telephone", telephone);
        ReglesSaisie.longueurMax(erreurs, "adresse", adresse, 100, "L'adresse");
    }
}
