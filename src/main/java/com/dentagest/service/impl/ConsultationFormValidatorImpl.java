package com.dentagest.service.impl;

import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.consultation.ConsultationCreateRequest;
import com.dentagest.dto.consultation.ConsultationUpdateRequest;
import com.dentagest.service.api.ConsultationFormValidator;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Règles de saisie d'une consultation (BF-15) et d'un acte réalisé (BF-16). */
public class ConsultationFormValidatorImpl implements ConsultationFormValidator {

    private static final int LONGUEUR_MAX_TEXTE = 500;

    @Override
    public Map<String, String> valider(ConsultationCreateRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("dateConsultation", "Formulaire vide.");
            return erreurs;
        }
        if (r.idDossier() == null) {
            erreurs.put("idDossier", "Le dossier médical est obligatoire.");
        }
        if (r.idMedecin() == null) {
            erreurs.put("idMedecin", "Le médecin est obligatoire.");
        }
        verifierContenu(erreurs, r.dateConsultation(), r.diagnostic(), r.remarque());
        return erreurs;
    }

    @Override
    public Map<String, String> valider(ConsultationUpdateRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("dateConsultation", "Formulaire vide.");
            return erreurs;
        }
        verifierContenu(erreurs, r.dateConsultation(), r.diagnostic(), r.remarque());
        return erreurs;
    }

    @Override
    public Map<String, String> valider(ActeRealiseRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("idAct", "Formulaire vide.");
            return erreurs;
        }
        if (r.idAct() == null) {
            erreurs.put("idAct", "Choisissez un acte du catalogue.");
        }
        // La dent est facultative (BF-16). Si elle est saisie : numérotation FDI, deux chiffres de 1 à 8 (ex. 38).
        if (!ReglesSaisie.estVide(r.numeroDent()) && !r.numeroDent().trim().matches("[1-8][1-8]")) {
            erreurs.put("numeroDent", "Numéro de dent invalide (exemple : 38).");
        }
        if (r.prixApplique() != null && r.prixApplique().signum() < 0) {
            erreurs.put("prixApplique", "Le prix appliqué ne peut pas être négatif.");
        }
        return erreurs;
    }

    private void verifierContenu(Map<String, String> erreurs, LocalDate date, String diagnostic, String remarque) {
        if (date == null) {
            erreurs.put("dateConsultation", "La date de la consultation est obligatoire.");
        } else if (date.isAfter(LocalDate.now())) {
            erreurs.put("dateConsultation", "La date de la consultation est invalide.");
        }
        if (diagnostic != null && diagnostic.trim().length() > LONGUEUR_MAX_TEXTE) {
            erreurs.put("diagnostic", "Le diagnostic ne doit pas dépasser 500 caractères.");
        }
        if (remarque != null && remarque.trim().length() > LONGUEUR_MAX_TEXTE) {
            erreurs.put("remarque", "La remarque ne doit pas dépasser 500 caractères.");
        }
    }
}