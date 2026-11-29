package com.dentagest.repository.api;

import com.dentagest.domain.Role;
import com.dentagest.domain.TypeRole;

/** Accès à la table role. */
public interface RoleRepo extends CrudRepo<Role, Long> {

    Role findByNom(TypeRole nom);
}
