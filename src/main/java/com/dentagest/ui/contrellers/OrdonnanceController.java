package com.dentagest.ui.contrellers;

import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.dto.ordonnance.PrescriptionRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.pdf.DocumentsPdfService;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.OrdonnanceService;
import java.io.File;
import java.util.List;

/** Reçoit les actions « Établir ordonnance », liste et export PDF (BF-19, BF-20, BF-23). */
public class OrdonnanceController {

    private final OrdonnanceService ordonnanceService;
    private final DocumentsPdfService pdfService;

    public OrdonnanceController(OrdonnanceService ordonnanceService, DocumentsPdfService pdfService) {
        this.ordonnanceService = ordonnanceService;
        this.pdfService = pdfService;
    }

    public Resultat<OrdonnanceDto> creer(Long idConsultation, List<PrescriptionRequest> lignes) {
        try {
            OrdonnanceDto cree = ordonnanceService.creer(new OrdonnanceCreateRequest(idConsultation, lignes));
            return Resultat.ok(cree, "L'ordonnance a été enregistrée.");
        } catch (ValidationException e) {
            return Resultat.echec(e.getMessage(), e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<List<OrdonnanceDto>> lister(Long idConsultation) {
        try {
            return Resultat.ok(ordonnanceService.listerParConsultation(idConsultation), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<File> exporterPdf(File fichier, OrdonnanceDto ordonnance, String nomPatient) {
        try {
            pdfService.exporterOrdonnance(fichier, ordonnance, nomPatient, nomMedecinCourant());
            return Resultat.ok(fichier, "Le PDF a été créé : " + fichier.getAbsolutePath());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    static String nomMedecinCourant() {
        String nom = UtilisateurCourant.getNomComplet();
        return nom == null ? "" : nom;
    }
}
