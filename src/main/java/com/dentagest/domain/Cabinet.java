package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Informations du cabinet dentaire (BF-05).
 * La version 1.0 ne gère qu'un seul cabinet.
 * Ces informations servent aussi d'en-tête aux documents PDF (BF-06).
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class Cabinet {
    private Long idCabinet;
    private String nom;
    private String adresse;
    private String telephone;
    private String email;
    /** Identifiant Commun de l'Entreprise : 15 chiffres. */
    private String ice;
}
