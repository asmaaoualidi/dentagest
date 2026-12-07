package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Antécédent de la liste de référence (BF-11) : diabète, allergie à la pénicilline…
 * CA-11 : un antécédent n'est enregistré qu'une seule fois dans la liste,
 * et peut être associé à plusieurs patients (table de jointure patient_antecedent).
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class Antecedent {
    private Long idAntecedent;
    private String nom;
    private CategorieAntecedent categorie;
}
