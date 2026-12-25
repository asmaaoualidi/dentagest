package com.dentagest.ui.controller;

import com.dentagest.domain.Sexe;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.patient.PatientPageDto;
import com.dentagest.dto.patient.PatientUpdateRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.PatientService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reçoit les actions de l'écran Patients (E-02) et appelle PatientService.
 * Il convertit aussi la date saisie (texte jj/mm/aaaa) en LocalDate.
 */
public class PatientController {

    /** uuuu + STRICT : refuse les dates impossibles comme 31/02/2000. */
    public static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    public Resultat<List<PatientDto>> rechercher(String motCle) {
        try {
            return Resultat.ok(patientService.rechercher(motCle), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<PatientPageDto> listerPage(int page, int taille, String motCle) {
        try {
            return Resultat.ok(patientService.listerPage(page, taille, motCle), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<PatientDto> creer(String cin, String nom, String prenom, String dateTexte, Sexe sexe,
                                      String telephone, String adresse) {
        Map<String, String> erreursDate = new LinkedHashMap<>();
        LocalDate date = lireDate(dateTexte, erreursDate);
        if (!erreursDate.isEmpty()) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", erreursDate);
        }
        try {
            PatientDto cree = patientService.creer(
                    new PatientCreateRequest(cin, nom, prenom, date, sexe, telephone, adresse));
            return Resultat.ok(cree, "Le patient « " + cree.nomComplet() + " » a été enregistré.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<PatientDto> modifier(Long idPatient, String cin, String nom, String prenom, String dateTexte,
                                         Sexe sexe, String telephone, String adresse) {
        Map<String, String> erreursDate = new LinkedHashMap<>();
        LocalDate date = lireDate(dateTexte, erreursDate);
        if (!erreursDate.isEmpty()) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", erreursDate);
        }
        try {
            PatientDto modifie = patientService.modifier(
                    new PatientUpdateRequest(idPatient, cin, nom, prenom, date, sexe, telephone, adresse));
            return Resultat.ok(modifie, "La fiche de « " + modifie.nomComplet() + " » a été modifiée.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** Texte vide → null (le service signalera le champ obligatoire). Texte mal formé → erreur. */
    private LocalDate lireDate(String texte, Map<String, String> erreurs) {
        if (texte == null || texte.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texte.trim(), FORMAT_DATE);
        } catch (DateTimeParseException e) {
            erreurs.put("dateNaissance", "Date invalide : utilisez le format jj/mm/aaaa.");
            return null;
        }
    }
}
