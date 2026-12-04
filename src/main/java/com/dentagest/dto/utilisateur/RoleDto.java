package com.dentagest.dto.utilisateur;

import com.dentagest.domain.TypeRole;

/** Rôle proposé dans la liste déroulante du formulaire utilisateur. */
public record RoleDto(Long idRole, TypeRole type, String description) {

    /** Texte affiché dans la liste déroulante. */
    @Override
    public String toString() {
        return type.getLibelle();
    }
}
