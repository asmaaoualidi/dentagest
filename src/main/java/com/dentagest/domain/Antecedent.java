
package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Antecedent {

    private Long idAntecedent;
    private String libelle;
    private String categorie;
    private String description;
}
