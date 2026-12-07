package com.dentagest.repository.api;

import com.dentagest.domain.Cabinet;

/** Accès à la table cabinet (plusieurs cabinets possibles). */
public interface CabinetRepo extends CrudRepo<Cabinet, Long> {

    /** Vrai si un autre cabinet a déjà cet ICE. idExclu = cabinet en cours de modification (null en création). */
    boolean existsByIce(String ice, Long idExclu);
}
