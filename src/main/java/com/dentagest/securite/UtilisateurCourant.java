package com.dentagest.securite;

import com.dentagest.domain.TypeRole;

/**
 * « Utilisateur courant » simulé, partagé par toute l'équipe.
 *
 * L'authentification (BF-01) est exclue du plan : personne ne saisit de mot de passe.
 * Au démarrage, on choisit un compte de démonstration et on ouvre sa session ici.
 * Ensuite, n'importe quel service peut savoir qui utilise l'application et avec quel rôle.
 *
 * Exemple pour tester un module seul :
 *   UtilisateurCourant.simuler("n.idrissi", TypeRole.SECRETAIRE);
 */
public final class UtilisateurCourant {

    private static Long idUser;
    private static String login;
    private static String nomComplet;
    private static TypeRole role;

    private UtilisateurCourant() {
        // Classe utilitaire : on ne crée pas d'objet, tout est statique.
    }

    /** Ouvre la session d'un compte réel de la base (choisi dans la fenêtre de simulation). */
    public static void ouvrirSession(Long id, String loginCompte, String nom, TypeRole roleCompte) {
        if (loginCompte == null || roleCompte == null) {
            throw new IllegalArgumentException("Le login et le rôle sont obligatoires");
        }
        idUser = id;
        login = loginCompte;
        nomComplet = nom;
        role = roleCompte;
    }

    /** Session rapide sans base de données : utile pour les tests de chaque membre. */
    public static void simuler(String loginCompte, TypeRole roleCompte) {
        ouvrirSession(null, loginCompte, loginCompte, roleCompte);
    }

    public static void fermerSession() {
        idUser = null;
        login = null;
        nomComplet = null;
        role = null;
    }

    public static boolean estConnecte() {
        return role != null;
    }

    public static Long getIdUser() {
        return idUser;
    }

    public static String getLogin() {
        return login;
    }

    public static String getNomComplet() {
        return nomComplet;
    }

    public static TypeRole getRole() {
        return role;
    }
}
