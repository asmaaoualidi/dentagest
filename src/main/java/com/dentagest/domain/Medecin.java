package com.dentagest.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Un médecin est un utilisateur avec des informations en plus (héritage User → Medecin).
 * En base, la table medecin partage la même clé que la table user.
 */
@Data @NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Medecin extends User {
    private String specialite;
    /** Numéro d'inscription à l'Ordre des médecins dentistes. */
    private String numeroOrdre;
}
