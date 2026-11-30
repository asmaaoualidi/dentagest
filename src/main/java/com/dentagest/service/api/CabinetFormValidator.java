package com.dentagest.service.api;

import com.dentagest.dto.cabinet.CabinetRequest;
import java.util.Map;

/** Contrôle des champs de l'écran Cabinet (une erreur par champ). */
public interface CabinetFormValidator {

    Map<String, String> valider(CabinetRequest request);
}
