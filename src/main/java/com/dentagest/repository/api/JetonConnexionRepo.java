package com.dentagest.repository.api;

import com.dentagest.domain.JetonConnexion;

/** Accès à la table jeton_connexion (« Se souvenir de moi », BF-01). */
public interface JetonConnexionRepo {

    JetonConnexion save(JetonConnexion jeton);

    /** Jeton correspondant à ce hash et pas encore expiré, ou null. */
    JetonConnexion findValide(String jetonHache);

    /** Supprime le jeton (déconnexion ou jeton refusé). */
    void deleteByHash(String jetonHache);

    /** Supprime tous les jetons d'un compte (mot de passe remplacé par l'administrateur). */
    void deleteByUser(Long idUser);

    /**
     * Supprime les jetons d'un compte, sauf celui dont le hash est donné
     * (l'utilisateur change son mot de passe : on garde le jeton de son poste, on annule les autres).
     */
    void deleteByUserSauf(Long idUser, String jetonHacheGarde);

    /** Supprime tous les jetons expirés (ménage fait à chaque connexion). */
    void deleteExpires();
}
