package com.dentagest.dto.antecedent;

import com.dentagest.domain.CategorieAntecedent;

/** Données saisies dans le formulaire d'un antécédent de la liste de référence (BF-11). */
public record AntecedentRequest(String nom, CategorieAntecedent categorie) {
}
