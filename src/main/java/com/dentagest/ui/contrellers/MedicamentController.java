package com.dentagest.ui.contrellers;

import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.dto.catalogue.MedicamentRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.MedicamentService;
import java.util.List;

/** Reçoit les actions de l'écran Médicaments (catalogue, BF-21) et appelle MedicamentService. */
public class MedicamentController {

    private static final String MESSAGE_CHAMPS = "Veuillez corriger les champs en rouge.";

    private final MedicamentService medicamentService;

    public MedicamentController(MedicamentService medicamentService) {
        this.medicamentService = medicamentService;
    }

    public Resultat<List<MedicamentDto>> lister() {
        try {
            return Resultat.ok(medicamentService.lister(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<MedicamentDto> creer(String nom, String forme, String dosage) {
        try {
            MedicamentDto cree = medicamentService.creer(new MedicamentRequest(null, nom, forme, dosage));
            return Resultat.ok(cree, "Le médicament « " + cree.nom() + " » a été enregistré.");
        } catch (ValidationException e) {
            return Resultat.echec(MESSAGE_CHAMPS, e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<MedicamentDto> modifier(Long idMedicament, String nom, String forme, String dosage) {
        try {
            MedicamentDto modifie = medicamentService.modifier(new MedicamentRequest(idMedicament, nom, forme, dosage));
            return Resultat.ok(modifie, "Le médicament « " + modifie.nom() + " » a été modifié.");
        } catch (ValidationException e) {
            return Resultat.echec(MESSAGE_CHAMPS, e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** RG-12 : le message de refus vient du service (« figure dans des prescriptions »). */
    public Resultat<Void> supprimer(Long idMedicament) {
        try {
            medicamentService.supprimer(idMedicament);
            return Resultat.ok(null, "Le médicament a été supprimé.");
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
