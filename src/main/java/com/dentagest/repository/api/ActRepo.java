package com.dentagest.repository.api;

import com.dentagest.domain.Act;

/** Accès à la table act (catalogue des actes). */
public interface ActRepo extends CrudRepo<Act, Long> {

    /** Vrai si un autre acte porte déjà ce nom. */
    boolean existsByNom(String nom, Long idExclu);

    /** Vrai si l'acte figure dans au moins une consultation. */
    boolean estUtilise(Long id);

    boolean deleteById(Long id);
}