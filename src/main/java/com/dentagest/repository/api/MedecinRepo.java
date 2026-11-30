package com.dentagest.repository.api;

import com.dentagest.domain.Medecin;

/**
 * Accès à la table medecin (partie « médecin » d'un compte).
 * La lecture complète d'un médecin se fait par UserRepo (jointure).
 */
public interface MedecinRepo {

    /** Insère la ligne medecin d'un compte déjà enregistré dans user. */
    void save(Medecin medecin);

    boolean update(Medecin medecin);

    /** Retire la partie médecin quand le compte change de rôle. */
    boolean deleteById(Long idUser);

    boolean existsById(Long idUser);

    /** Vrai si un autre médecin a déjà ce numéro d'ordre. */
    boolean existsByNumeroOrdre(String numeroOrdre, Long idExclu);
}
