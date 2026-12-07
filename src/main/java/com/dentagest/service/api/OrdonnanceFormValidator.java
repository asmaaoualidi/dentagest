package com.dentagest.service.api;

import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import java.util.Map;

/** Vérifie la saisie d'une ordonnance : au moins une prescription, quantités strictement positives. */
public interface OrdonnanceFormValidator {
    Map<String, String> valider(OrdonnanceCreateRequest requete);
}
