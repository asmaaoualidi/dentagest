package com.dentagest.domain;

/** Sexe d'un patient (BF-07). */
public enum Sexe {
    HOMME("Homme"),
    FEMME("Femme");

    private final String libelle;

    Sexe(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Texte affiché dans les listes déroulantes (« Homme » au lieu de « HOMME »). */
    @Override
    public String toString() {
        return libelle;
    }
}
