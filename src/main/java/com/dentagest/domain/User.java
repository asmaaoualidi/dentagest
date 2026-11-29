package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Compte utilisateur de l'application (BF-02).
 * Le mot de passe est toujours stocké sous forme hachée (BNF-01).
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class User {
    private Long idUser;
    private String nom;
    private String prenom;
    private String login;
    /** Hash du mot de passe, jamais le mot de passe en clair. */
    private String motDePasse;
    private String telephone;
    private StatutCompte statut;
    /** Un seul rôle par compte (RG-03). */
    private Role role;
    private Long idCabinet;

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public boolean estActif() {
        return statut == StatutCompte.ACTIF;
    }

    /** Raccourci : type du rôle du compte, ou null si aucun rôle n'est chargé. */
    public TypeRole getTypeRole() {
        if (role == null) {
            return null;
        }
        return role.getNom();
    }
}
