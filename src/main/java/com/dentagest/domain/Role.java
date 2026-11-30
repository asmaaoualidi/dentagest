package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Rôle attribué à un compte : administrateur, médecin ou secrétaire (BF-03). */
@Data @NoArgsConstructor @AllArgsConstructor
public class Role {
    private Long idRole;
    private TypeRole nom;
    private String description;
}
