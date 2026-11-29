package com.dentagest.securite;

/**
 * Légende de la matrice des autorisations du cahier des charges :
 * G = Gérer, C = Consulter, N = Aucun accès.
 */
public enum NiveauAcces {
    /** G : créer, modifier, valider ou réaliser l'opération. */
    GERER,
    /** C : visualiser sans modifier. */
    CONSULTER,
    /** N : aucun accès. */
    AUCUN
}
