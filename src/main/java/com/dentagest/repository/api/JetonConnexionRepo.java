package com.dentagest.repository.api;

import com.dentagest.domain.JetonConnexion;

/** Accès à la table jeton_connexion (« Se souvenir de moi », BF-01). */
public interface JetonConnexionRepo {

    JetonConnexion save(JetonConnexion jeton);

    /** Jeton correspondant à ce hash et pas encore expiré, ou null. */
    JetonConnexion findValide(String jetonHache);

    /** Supprime le jeton (déconnexion ou jeton refusé). */
    void deleteByHash(String jetonHache);

    /** Supprime tous les jetons expirés (ménage fait à chaque connexion). */
    void deleteExpires();
}
