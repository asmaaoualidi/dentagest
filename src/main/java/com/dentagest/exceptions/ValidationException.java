package com.dentagest.exceptions;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formulaire invalide. Contient une erreur par champ
 * (clé = nom du champ, valeur = message à afficher sous le champ).
 */
public class ValidationException extends ServiceException {

    private static final long serialVersionUID = 1L;

    private final Map<String, String> erreurs;

    public ValidationException(Map<String, String> erreurs) {
        super(String.join("\n", erreurs.values()));
        this.erreurs = new LinkedHashMap<>(erreurs);
    }

    /** Raccourci pour une seule erreur. */
    public ValidationException(String champ, String message) {
        this(Map.of(champ, message));
    }

    public Map<String, String> getErreurs() {
        return erreurs;
    }
}
