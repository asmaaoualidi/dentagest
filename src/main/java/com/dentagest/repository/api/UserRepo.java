package com.dentagest.repository.api;

import com.dentagest.domain.StatutCompte;
import com.dentagest.domain.TypeRole;
import com.dentagest.domain.User;
import java.util.List;

/**
 * Accès à la table user.
 * Les lectures joignent role et medecin : un compte médecin est renvoyé comme objet Medecin.
 */
public interface UserRepo extends CrudRepo<User, Long> {

    User findByLogin(String login);

    /**
     * Vrai si un autre compte utilise déjà ce login (CA-02).
     * idExclu : compte à ignorer (celui qu'on modifie), ou null à la création.
     */
    boolean existsByLogin(String login, Long idExclu);

    /** Recherche par nom, prénom ou login. */
    List<User> rechercher(String motCle);

    List<User> findByStatut(StatutCompte statut);

    List<User> findByRole(TypeRole role);

    boolean updateStatut(Long idUser, StatutCompte statut);

    boolean updateMotDePasse(Long idUser, String motDePasseHache);
}
