package com.dentagest.ui.contrellers;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.CabinetService;

/** Reçoit les actions de l'écran Cabinet et appelle CabinetService. */
public class CabinetController {

    private final CabinetService cabinetService;

    public CabinetController(CabinetService cabinetService) {
        this.cabinetService = cabinetService;
    }

    public Resultat<CabinetDto> charger() {
        try {
            return Resultat.ok(cabinetService.getCabinet(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<CabinetDto> enregistrer(CabinetRequest request) {
        try {
            CabinetDto cabinet = cabinetService.enregistrer(request);
            return Resultat.ok(cabinet, "Les informations du cabinet ont été enregistrées.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<EnTeteDocumentDto> enTeteDocuments() {
        try {
            return Resultat.ok(cabinetService.getEnTeteDocuments(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
