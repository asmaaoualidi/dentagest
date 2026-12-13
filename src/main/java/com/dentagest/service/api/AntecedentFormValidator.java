package com.dentagest.service.api;

import com.dentagest.dto.antecedent.AntecedentRequest;
import java.util.Map;

/** Contrôle des champs du formulaire d'un antécédent. Une map vide = formulaire valide. */
public interface AntecedentFormValidator {

    Map<String, String> valider(AntecedentRequest request);
}
