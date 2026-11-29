package com.dentagest.ui.contrellers;

import java.util.Map;

/**
 * Réponse d'un contrôleur à l'écran.
 * - succes = true  : valeur contient le résultat, message peut être affiché en confirmation ;
 * - succes = false : message explique l'erreur, erreurs contient les messages à afficher sous chaque champ.
 */
public record Resultat<T>(boolean succes, T valeur, String message, Map<String, String> erreurs) {

    public static <T> Resultat<T> ok(T valeur, String message) {
        return new Resultat<>(true, valeur, message, Map.of());
    }

    public static <T> Resultat<T> echec(String message) {
        return new Resultat<>(false, null, message, Map.of());
    }

    public static <T> Resultat<T> echec(String message, Map<String, String> erreurs) {
        return new Resultat<>(false, null, message, erreurs);
    }
}
