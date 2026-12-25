package com.dentagest.ui.controller;

import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.consultation.ConsultationCreateRequest;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.dto.consultation.ConsultationUpdateRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.ConsultationService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reçoit les actions de l'écran E-05 Consultation et appelle ConsultationService.
 * Il convertit la date (jj/mm/aaaa) et le prix saisis en texte, et prend le médecin connecté comme auteur.
 */
public class ConsultationController {

    private static final String MESSAGE_CHAMPS = "Veuillez corriger les champs en rouge.";

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    public Resultat<List<ConsultationDto>> listerParDossier(Long idDossier) {
        try {
            return Resultat.ok(consultationService.listerParDossier(idDossier), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<ConsultationDto> trouver(Long idConsultation) {
        try {
            return Resultat.ok(consultationService.trouverParId(idConsultation), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<ConsultationDto> creer(Long idDossier, String dateTexte, String diagnostic, String remarque,
                                           List<Long> idActs) {
        Long idMedecin = UtilisateurCourant.getIdUser();
        if (idMedecin == null) {
            return Resultat.echec("Médecin non identifié : ouvrez la session avec un compte médecin de la base.");
        }
        Map<String, String> erreursDate = new LinkedHashMap<>();
        LocalDate date = lireDate(dateTexte, erreursDate);
        if (!erreursDate.isEmpty()) {
            return Resultat.echec(MESSAGE_CHAMPS, erreursDate);
        }
        try {
            ConsultationDto cree = consultationService.creerAvecActes(
                    new ConsultationCreateRequest(idDossier, idMedecin, date, diagnostic, remarque), idActs);
            return Resultat.ok(cree, "La consultation a été enregistrée.");
        } catch (ValidationException e) {
            return Resultat.echec(MESSAGE_CHAMPS, e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<ConsultationDto> modifier(Long idConsultation, String dateTexte, String diagnostic,
                                              String remarque) {
        Map<String, String> erreursDate = new LinkedHashMap<>();
        LocalDate date = lireDate(dateTexte, erreursDate);
        if (!erreursDate.isEmpty()) {
            return Resultat.echec(MESSAGE_CHAMPS, erreursDate);
        }
        try {
            ConsultationDto modifie = consultationService.modifier(
                    new ConsultationUpdateRequest(idConsultation, date, diagnostic, remarque));
            return Resultat.ok(modifie, "La consultation a été modifiée.");
        } catch (ValidationException e) {
            return Resultat.echec(MESSAGE_CHAMPS, e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** Prix vide = prix de base du catalogue. Dent vide = acte sans dent précise. */
    public Resultat<ConsultationDto> ajouterActe(Long idConsultation, Long idAct, String numeroDent,
                                                 String prixTexte) {
        Map<String, String> erreursPrix = new LinkedHashMap<>();
        BigDecimal prix = lirePrix(prixTexte, erreursPrix);
        if (!erreursPrix.isEmpty()) {
            return Resultat.echec(MESSAGE_CHAMPS, erreursPrix);
        }
        try {
            ConsultationDto maj = consultationService.ajouterActe(
                    new ActeRealiseRequest(idConsultation, idAct, numeroDent, prix));
            return Resultat.ok(maj, "L'acte a été ajouté. Total : " + maj.total() + " MAD.");
        } catch (ValidationException e) {
            return Resultat.echec(MESSAGE_CHAMPS, e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<ConsultationDto> retirerActe(Long idConsultation, Long idConsultationActe) {
        try {
            ConsultationDto maj = consultationService.retirerActe(idConsultation, idConsultationActe);
            return Resultat.ok(maj, "L'acte a été retiré.");
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<Boolean> estTerminee(Long idConsultation) {
        try {
            return Resultat.ok(consultationService.estTerminee(idConsultation), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<Boolean> terminer(Long idConsultation) {
        try {
            consultationService.terminer(idConsultation);
            return Resultat.ok(true, "La consultation est terminée.");
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    private LocalDate lireDate(String texte, Map<String, String> erreurs) {
        if (texte == null || texte.trim().isEmpty()) {
            return null; // le validateur signale « date obligatoire »
        }
        try {
            return LocalDate.parse(texte.trim(), PatientController.FORMAT_DATE);
        } catch (DateTimeParseException e) {
            erreurs.put("dateConsultation", "Date invalide (format jj/mm/aaaa, exemple : 15/11/2026).");
            return null;
        }
    }

    private BigDecimal lirePrix(String texte, Map<String, String> erreurs) {
        if (texte == null || texte.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(texte.trim().replace(',', '.').replace(" ", ""));
        } catch (NumberFormatException e) {
            erreurs.put("prixApplique", "Prix invalide : saisissez un nombre (exemple : 300 ou 300,50).");
            return null;
        }
    }
}