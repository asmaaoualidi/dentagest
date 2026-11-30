package com.dentagest.service.api;

import com.dentagest.domain.TypeRole;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import java.util.Map;

/**
 * Contrôle des champs du formulaire utilisateur.
 * Retourne une erreur par champ ; une map vide signifie « formulaire valide ».
 */
public interface UserFormValidator {

    Map<String, String> valider(UserCreateRequest request, TypeRole roleChoisi);

    Map<String, String> valider(UserUpdateRequest request, TypeRole roleChoisi);
}
