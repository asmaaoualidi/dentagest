package com.dentagest.repository.api;

import java.util.List;

/**
 * Contrat commun à tous les repositories (DAO).
 * T = type de l'entité, ID = type de son identifiant.
 *
 * Pas de suppression physique : le cahier des charges demande de conserver l'historique
 * (désactivation ou annulation à la place).
 */
public interface CrudRepo<T, ID> {

    List<T> findAll();

    /** Retourne l'élément, ou null s'il n'existe pas. */
    T findById(ID id);

    /** Insère l'élément et lui affecte l'identifiant généré par MySQL. */
    T save(T element);

    /** Retourne vrai si une ligne a été modifiée. */
    boolean update(T element);

    boolean delete(T element);
    boolean deleteById(ID id);
}
