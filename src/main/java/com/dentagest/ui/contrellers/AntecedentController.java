package com.dentagest.ui.contrellers;

import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.antecedent.AntecedentRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.AntecedentService;
import java.util.List;

/** Reçoit les actions des écrans d'antécédents et appelle AntecedentService. */
public class AntecedentController {

    private final AntecedentService antecedentService;

    public AntecedentController(AntecedentService antecedentService) {
        this.antecedentService = antecedentService;
    }

    public Resultat<List<AntecedentDto>> listerReference() {
        try {
            return Resultat.ok(antecedentService.listerReference(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<AntecedentDto> creer(AntecedentRequest request) {
        try {
            AntecedentDto cree = antecedentService.creer(request);
            return Resultat.ok(cree, "L'antécédent « " + cree.nom() + " » a été ajouté à la liste.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<AntecedentDto> modifier(Long idAntecedent, AntecedentRequest request) {
        try {
            AntecedentDto modifie = antecedentService.modifier(idAntecedent, request);
            return Resultat.ok(modifie, "L'antécédent « " + modifie.nom() + " » a été modifié.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<Void> supprimer(AntecedentDto antecedent) {
        try {
            antecedentService.supprimer(antecedent.idAntecedent());
            return Resultat.ok(null, "L'antécédent « " + antecedent.nom() + " » a été supprimé de la liste.");
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<List<AntecedentDto>> listerDuPatient(Long idPatient) {
        try {
            return Resultat.ok(antecedentService.listerDuPatient(idPatient), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<Void> ajouterAuPatient(Long idPatient, AntecedentDto antecedent) {
        try {
            antecedentService.ajouterAuPatient(idPatient, antecedent.idAntecedent());
            return Resultat.ok(null, null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<Void> retirerDuPatient(Long idPatient, AntecedentDto antecedent) {
        try {
            antecedentService.retirerDuPatient(idPatient, antecedent.idAntecedent());
            return Resultat.ok(null, null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
