package com.dentagest.ui.contrellers;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.CabinetService;
import java.util.List;

/** Reçoit les actions de l'écran Cabinets et appelle CabinetService. */
public class CabinetController {

    private final CabinetService cabinetService;

    public CabinetController(CabinetService cabinetService) {
        this.cabinetService = cabinetService;
    }

    public Resultat<List<CabinetDto>> lister() {
        try {
            return Resultat.ok(cabinetService.listerCabinets(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<CabinetDto> creer(CabinetRequest request) {
        try {
            CabinetDto cabinet = cabinetService.creer(request);
            return Resultat.ok(cabinet, "Le cabinet « " + cabinet.nom() + " » a été créé.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<CabinetDto> modifier(Long idCabinet, CabinetRequest request) {
        try {
            CabinetDto cabinet = cabinetService.modifier(idCabinet, request);
            return Resultat.ok(cabinet, "Le cabinet « " + cabinet.nom() + " » a été modifié.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** En-tête des documents du cabinet choisi (aperçu). */
    public Resultat<EnTeteDocumentDto> enTeteDocuments(Long idCabinet) {
        try {
            return Resultat.ok(cabinetService.getEnTeteDocuments(idCabinet), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
