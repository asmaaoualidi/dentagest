package com.dentagest.securite;

import com.dentagest.domain.TypeRole;

/**
 * « Utilisateur courant », partagé par toute l'équipe.
 *
 * La session est ouverte ici par AuthServiceImpl après la connexion (BF-01),
 * ou au lancement grâce au jeton « Se souvenir de moi ».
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
    /** Cabinet de l'utilisateur : sert à l'en-tête des documents PDF (BF-06). */
    private static Long idCabinet;

    private UtilisateurCourant() {
        // Classe utilitaire : on ne crée pas d'objet, tout est statique.
    }

    /** Ouvre la session d'un compte réel de la base (appelé par AuthServiceImpl). */
    public static void ouvrirSession(Long id, String loginCompte, String nom, TypeRole roleCompte,
                                     Long cabinetCompte) {
        ouvrirSession(id, loginCompte, nom, roleCompte);
        idCabinet = cabinetCompte;
    }

    /** Ouvre une session sans cabinet (gardée pour les autres modules). */
    public static void ouvrirSession(Long id, String loginCompte, String nom, TypeRole roleCompte) {
        if (loginCompte == null || roleCompte == null) {
            throw new IllegalArgumentException("Le login et le rôle sont obligatoires");
        }
        idUser = id;
        login = loginCompte;
        nomComplet = nom;
        role = roleCompte;
        idCabinet = null;
    }

    /** Session rapide sans base de données : utile pour les tests de chaque membre. */
    public static void simuler(String loginCompte, TypeRole roleCompte) {
        ouvrirSession(null, loginCompte, loginCompte, roleCompte);
    }

    /** Session simulée dans un cabinet donné (les patients sont rangés par cabinet). */
    public static void simuler(String loginCompte, TypeRole roleCompte, Long cabinetCompte) {
        ouvrirSession(null, loginCompte, loginCompte, roleCompte, cabinetCompte);
    }

    public static void fermerSession() {
        idUser = null;
        login = null;
        nomComplet = null;
        role = null;
        idCabinet = null;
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

    public static Long getIdCabinet() {
        return idCabinet;
    }
}
