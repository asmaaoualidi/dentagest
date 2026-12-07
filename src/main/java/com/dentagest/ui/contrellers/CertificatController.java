package com.dentagest.ui.contrellers;

import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.certificat.CertificatRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.pdf.DocumentsPdfService;
import com.dentagest.service.api.CertificatService;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reçoit les actions « Établir certificat », liste et export PDF (BF-22, BF-23). */
public class CertificatController {

    private static final String MESSAGE_CHAMPS = "Veuillez corriger les champs en rouge.";

    private final CertificatService certificatService;
    private final DocumentsPdfService pdfService;

    public CertificatController(CertificatService certificatService, DocumentsPdfService pdfService) {
        this.certificatService = certificatService;
        this.pdfService = pdfService;
    }

    /** La durée est saisie en texte : vide ou mal formée = erreur sous le champ « dureeRepos ». */
    public Resultat<CertificatDto> creer(Long idConsultation, String dureeTexte, String contenu) {
        Map<String, String> erreursDuree = new LinkedHashMap<>();
        Integer duree = lireDuree(dureeTexte, erreursDuree);
        if (!erreursDuree.isEmpty()) {
            return Resultat.echec(MESSAGE_CHAMPS, erreursDuree);
        }
        try {
            CertificatDto cree = certificatService.creer(new CertificatRequest(idConsultation, duree, contenu));
            return Resultat.ok(cree, "Le certificat a été enregistré.");
        } catch (ValidationException e) {
            return Resultat.echec(MESSAGE_CHAMPS, e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<List<CertificatDto>> lister(Long idConsultation) {
        try {
            return Resultat.ok(certificatService.listerParConsultation(idConsultation), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<File> exporterPdf(File fichier, CertificatDto certificat, String nomPatient) {
        try {
            pdfService.exporterCertificat(fichier, certificat, nomPatient, OrdonnanceController.nomMedecinCourant());
            return Resultat.ok(fichier, "Le PDF a été créé : " + fichier.getAbsolutePath());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    private Integer lireDuree(String texte, Map<String, String> erreurs) {
        if (texte == null || texte.trim().isEmpty()) {
            return null; // le validateur signale « durée obligatoire »
        }
        try {
            return Integer.valueOf(texte.trim());
        } catch (NumberFormatException e) {
            erreurs.put("dureeRepos", "Durée invalide : saisissez un nombre entier de jours (exemple : 3).");
            return null;
        }
    }
}
