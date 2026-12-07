package com.dentagest.domain;

/**
 * Catégorie d'un antécédent (BF-11).
 * Le nom de la constante (ex. ALLERGIE) est enregistré dans la colonne antecedent.categorie.
 */
public enum CategorieAntecedent {
    MALADIE("Maladie chronique"),
    ALLERGIE("Allergie"),
    TRAITEMENT("Traitement en cours"),
    CHIRURGIE("Antécédent chirurgical"),
    HABITUDE("Habitude de vie");

    private final String libelle;

    CategorieAntecedent(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Texte affiché dans les listes déroulantes et les tableaux. */
    @Override
    public String toString() {
        return libelle;
    }
}
