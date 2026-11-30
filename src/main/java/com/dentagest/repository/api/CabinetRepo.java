package com.dentagest.repository.api;

import com.dentagest.domain.Cabinet;

/** Accès à la table cabinet. */
public interface CabinetRepo extends CrudRepo<Cabinet, Long> {

    /** Le cabinet unique de la version 1.0 (CA-05), ou null s'il n'est pas encore enregistré. */
    Cabinet findUnique();
}
