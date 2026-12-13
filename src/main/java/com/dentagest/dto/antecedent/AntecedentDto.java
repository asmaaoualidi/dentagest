package com.dentagest.dto.antecedent;

import com.dentagest.domain.CategorieAntecedent;

/**
 * Antécédent affiché à l'écran.
 * nombrePatients : combien de patients l'ont (affiché dans la liste de référence ; 0 dans la fiche d'un patient).
 */
public record AntecedentDto(Long idAntecedent, String nom, CategorieAntecedent categorie, int nombrePatients) {

    /** Texte affiché dans la liste déroulante « Ajouter un antécédent ». */
    @Override
    public String toString() {
        return nom + " (" + categorie.getLibelle() + ")";
    }
}
