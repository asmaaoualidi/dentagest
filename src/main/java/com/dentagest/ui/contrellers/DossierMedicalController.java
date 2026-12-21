package com.dentagest.ui.contrellers;

import com.dentagest.dto.dossier.DossierMedicalDto;
import com.dentagest.dto.dossier.MedecinChoixDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.DossierMedicalService;
import java.util.List;

/** Reçoit les actions de la fenêtre du dossier médical et renvoie un Resultat lisible. */
public class DossierMedicalController {

    private final DossierMedicalService service;

    public DossierMedicalController(DossierMedicalService service) {
        this.service = service;
    }

    public Resultat<DossierMedicalDto> trouverParPatient(Long idPatient) {
        try {
            return Resultat.ok(service.trouverParPatient(idPatient), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<List<MedecinChoixDto>> listerMedecins() {
        try {
            return Resultat.ok(service.listerMedecins(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<DossierMedicalDto> choisirMedecinTraitant(Long idPatient, Long idMedecin) {
        try {
            return Resultat.ok(service.choisirMedecinTraitant(idPatient, idMedecin), "Médecin traitant enregistré.");
        } catch (ValidationException e) {
            return Resultat.echec(e.getErreurs().values().iterator().next(), e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<DossierMedicalDto> modifierObservations(Long idPatient, String observations) {
        try {
            return Resultat.ok(service.modifierObservations(idPatient, observations), "Observations enregistrées.");
        } catch (ValidationException e) {
            return Resultat.echec(e.getErreurs().values().iterator().next(), e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
