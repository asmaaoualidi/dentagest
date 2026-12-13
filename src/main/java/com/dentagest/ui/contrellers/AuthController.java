package com.dentagest.ui.contrellers;

import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.service.api.AuthService;

/**
 * Reçoit les actions de l'écran de connexion (E-01) et du bouton « Se déconnecter ».
 * Transforme les exceptions en Resultat : la vue n'affiche que des messages.
 */
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public Resultat<Void> connecter(String login, char[] motDePasse, boolean seSouvenir) {
        try {
            authService.connecter(login, new String(motDePasse), seSouvenir);
            return Resultat.ok(null, null);
        } catch (ServiceException e) {
            return Resultat.echec(e.getMessage());
        } catch (RepositoryException e) {
            return Resultat.echec("Connexion à la base impossible. Réessayez plus tard.");
        }
    }

    /** Vrai si la session a été rouverte grâce au jeton « Se souvenir de moi ». */
    public boolean reconnecterAutomatiquement() {
        try {
            return authService.reconnecterAutomatiquement();
        } catch (ServiceException | RepositoryException e) {
            return false; // en cas de problème, on affiche simplement l'écran de connexion
        }
    }

    public void deconnecter() {
        try {
            authService.deconnecter();
        } catch (ServiceException | RepositoryException e) {
            System.err.println("Déconnexion : " + e.getMessage());
        }
    }
}
