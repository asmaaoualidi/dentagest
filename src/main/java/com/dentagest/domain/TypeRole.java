package com.dentagest.domain;

/**
 * Les trois rôles possibles d'un compte (BF-03, RG-03).
 * Chaque compte possède exactement un de ces rôles.
 */
public enum TypeRole {
    ADMINISTRATEUR("Administrateur"),
    MEDECIN("Médecin"),
    SECRETAIRE("Secrétaire");

    private final String libelle;

    TypeRole(String libelle) {
        this.libelle = libelle;
    }

    /** Nom affiché à l'écran (avec accents). */
    public String getLibelle() {
        return libelle;
    }
}
