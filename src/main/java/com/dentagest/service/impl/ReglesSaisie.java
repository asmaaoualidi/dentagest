package com.dentagest.service.impl;

import java.util.Map;

/**
 * Petites règles de saisie réutilisées par les validateurs du module.
 * Chaque méthode ajoute un message dans la map « erreurs » si le champ est incorrect.
 */
final class ReglesSaisie {

    /** Téléphone marocain : 10 chiffres commençant par 05, 06 ou 07 (les espaces sont acceptés). */
    static final String TELEPHONE = "0[5-7][0-9]{8}";
    static final String EMAIL = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    /** Lettres (avec accents), espaces, tirets et apostrophes. */
    static final String NOM = "[\\p{L} '\\-]+";

    private ReglesSaisie() {
    }

    static boolean estVide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }

    /** Supprime les espaces (« 06 12 34 56 78 » devient « 0612345678 »). */
    static String sansEspaces(String valeur) {
        return valeur == null ? null : valeur.replace(" ", "");
    }

    static void obligatoire(Map<String, String> erreurs, String champ, String valeur, String libelle) {
        if (estVide(valeur)) {
            erreurs.put(champ, libelle + " est obligatoire.");
        }
    }

    static void longueurMax(Map<String, String> erreurs, String champ, String valeur, int max, String libelle) {
        if (!erreurs.containsKey(champ) && valeur != null && valeur.trim().length() > max) {
            erreurs.put(champ, libelle + " ne doit pas dépasser " + max + " caractères.");
        }
    }

    static void nomPropre(Map<String, String> erreurs, String champ, String valeur, String libelle) {
        obligatoire(erreurs, champ, valeur, libelle);
        if (!erreurs.containsKey(champ) && !valeur.trim().matches(NOM)) {
            erreurs.put(champ, libelle + " ne doit contenir que des lettres.");
        }
        longueurMax(erreurs, champ, valeur, 50, libelle);
    }

    /** Téléphone facultatif : vérifié seulement s'il est rempli. */
    static void telephoneFacultatif(Map<String, String> erreurs, String champ, String valeur) {
        if (!estVide(valeur) && !sansEspaces(valeur.trim()).matches(TELEPHONE)) {
            erreurs.put(champ, "Téléphone invalide (10 chiffres, ex. 0612345678).");
        }
    }

    static void telephoneObligatoire(Map<String, String> erreurs, String champ, String valeur) {
        obligatoire(erreurs, champ, valeur, "Le téléphone");
        if (!erreurs.containsKey(champ)) {
            telephoneFacultatif(erreurs, champ, valeur);
        }
    }

    /**
     * Règle du mot de passe : au moins 8 caractères, avec au moins une lettre et un chiffre.
     * Utilisée à la création d'un compte (administrateur) et au changement de mot de passe (utilisateur).
     */
    static void motDePasse(Map<String, String> erreurs, String champ, String motDePasse) {
        boolean contientLettre = false;
        boolean contientChiffre = false;
        for (char c : motDePasse.toCharArray()) {
            if (Character.isLetter(c)) {
                contientLettre = true;
            }
            if (Character.isDigit(c)) {
                contientChiffre = true;
            }
        }
        if (motDePasse.length() < 8 || !contientLettre || !contientChiffre) {
            erreurs.put(champ, "Mot de passe : 8 caractères minimum, avec lettres et chiffres.");
        }
    }
}
