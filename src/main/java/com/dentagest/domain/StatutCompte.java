package com.dentagest.domain;

/**
 * Statut d'un compte utilisateur (BF-02).
 * Un compte désactivé est conservé dans la base mais ne peut plus ouvrir de session.
 */
public enum StatutCompte {
    ACTIF("Actif"),
    DESACTIVE("Désactivé");

    private final String libelle;

    StatutCompte(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
