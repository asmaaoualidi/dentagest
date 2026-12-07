package com.dentagest.ui.contrellers;

import com.dentagest.domain.StatutCompte;
import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.utilisateur.RoleDto;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.UserService;
import java.util.List;

/**
 * Reçoit les actions de l'écran Utilisateurs, appelle UserService
 * et transforme les exceptions en Resultat lisible par la vue.
 * La vue ne voit jamais d'exception ni de SQL.
 */
public class UtilisateurController {

    private final UserService userService;

    public UtilisateurController(UserService userService) {
        this.userService = userService;
    }

    public Resultat<List<UserDto>> rechercher(String motCle) {
        try {
            return Resultat.ok(userService.rechercher(motCle), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<List<RoleDto>> listerRoles() {
        try {
            return Resultat.ok(userService.listerRoles(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<List<CabinetDto>> listerCabinets() {
        try {
            return Resultat.ok(userService.listerCabinets(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<UserDto> creer(UserCreateRequest request) {
        try {
            UserDto cree = userService.creer(request);
            return Resultat.ok(cree, "Le compte « " + cree.login() + " » a été créé.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<UserDto> modifier(UserUpdateRequest request) {
        try {
            UserDto modifie = userService.modifier(request);
            String message = "Le compte « " + modifie.login() + " » a été modifié.";
            if (modifie.idUser().equals(UtilisateurCourant.getIdUser())) {
                message = message + " Un changement de rôle s'appliquera à la prochaine session.";
            }
            return Resultat.ok(modifie, message);
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** Désactive un compte actif, ou réactive un compte désactivé. */
    public Resultat<UserDto> changerStatut(UserDto compte) {
        try {
            if (compte.statut() == StatutCompte.ACTIF) {
                UserDto resultat = userService.desactiver(compte.idUser());
                return Resultat.ok(resultat, "Le compte « " + compte.login()
                        + " » est désactivé : il ne peut plus ouvrir de session.");
            }
            UserDto resultat = userService.activer(compte.idUser());
            return Resultat.ok(resultat, "Le compte « " + compte.login() + " » est de nouveau actif.");
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** Comptes proposés dans la fenêtre de simulation de session. */
    public Resultat<List<UserDto>> listerComptesActifs() {
        try {
            return Resultat.ok(userService.listerComptesActifs(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** Ouvre la session simulée du compte choisi. */
    public void ouvrirSession(UserDto compte) {
        UtilisateurCourant.ouvrirSession(compte.idUser(), compte.login(), compte.nomComplet(), compte.role(),
                compte.idCabinet());
    }
}
