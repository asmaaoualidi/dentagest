package com.dentagest.repository.api;

import com.dentagest.domain.Medicament;

/** Accès à la table medicament (catalogue des médicaments). */
public interface MedicamentRepo extends CrudRepo<Medicament, Long> {

    boolean existsByNom(String nom, Long idExclu);

    /** RG-12 : vrai si le médicament figure dans au moins une prescription. */
    boolean estUtilise(Long id);

    boolean deleteById(Long id);
}