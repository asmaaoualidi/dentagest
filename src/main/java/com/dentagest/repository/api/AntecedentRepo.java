package com.dentagest.repository.api;

import com.dentagest.domain.Antecedent;

/** Accès à la table antecedent (liste de référence). */
public interface AntecedentRepo extends CrudRepo<Antecedent, Long> {

    /** Vrai si un autre antécédent porte déjà ce nom (CA-11). idExclu = antécédent modifié (null en création). */
    boolean existsByNom(String nom, Long idExclu);
}
