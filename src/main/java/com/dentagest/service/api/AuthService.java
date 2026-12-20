package com.dentagest.service.api;

import com.dentagest.dto.utilisateur.ProfilDto;

/**
 * Cas d'utilisation « S'authentifier » (BF-01, maquette E-01), avec l'option « Se souvenir de moi ».
 * Accessible à tous : c'est justement ce qui ouvre la session.
 */
public interface AuthService {

    /**
     * Vérifie le login et le mot de passe, puis ouvre la session (UtilisateurCourant).
     * CA-01 : en cas d'échec, un seul message générique, quelle que soit la cause.
     * CA-02 : un compte désactivé est refusé.
     *
     * @param seSouvenir vrai si la case « Se souvenir de moi » est cochée
     */
    void connecter(String login, String motDePasse, boolean seSouvenir);

    /**
     * Au lancement : rouvre la session si un jeton « Se souvenir de moi » valide existe sur ce poste.
     * Retourne vrai si la session est ouverte, faux s'il faut afficher l'écran de connexion.
     */
    boolean reconnecterAutomatiquement();

    /** Ferme la session et oublie le jeton du poste (il faudra ressaisir le mot de passe). */
    void deconnecter();

    /**
     * L'utilisateur connecté remplace son mot de passe (use case « Changer son mot de passe »).
     * Vérifie l'ancien mot de passe, la règle des 8 caractères et la confirmation,
     * puis enregistre le nouveau hash. « Se souvenir de moi » reste sur ce poste
     * et est annulé sur les autres postes du compte.
     * En cas d'erreur : ValidationException, avec un message par champ.
     */
    void changerMotDePasse(String ancien, String nouveau, String confirmation);

    /** Profil de l'utilisateur connecté (getCurrentProfile du code du professeur). */
    ProfilDto monProfil();

    /**
     * L'utilisateur connecté modifie son nom, son prénom et son téléphone (updateCurrentProfile).
     * Le login, le rôle et le cabinet restent gérés par l'administrateur.
     */
    ProfilDto modifierMonProfil(String nom, String prenom, String telephone);
}
