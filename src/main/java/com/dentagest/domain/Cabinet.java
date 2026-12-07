package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Informations d'un cabinet dentaire (BF-05).
 * Remarque du professeur : l'application peut gérer plusieurs cabinets.
 * Chaque utilisateur travaille dans un cabinet ; ses informations servent d'en-tête aux PDF (BF-06).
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
