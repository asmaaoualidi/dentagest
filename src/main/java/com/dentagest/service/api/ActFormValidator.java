package com.dentagest.service.api;

import com.dentagest.dto.catalogue.ActRequest;
import java.util.Map;

/** Vérifie la saisie d'un acte. Renvoie les erreurs par champ (vide si tout est correct). */
public interface ActFormValidator {
    Map<String, String> valider(ActRequest requete);
}