package com.dentagest.service.impl;

import com.dentagest.domain.TypeRole;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import com.dentagest.service.api.UserFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Règles du formulaire utilisateur.
 * Les règles qui demandent la base (login déjà utilisé…) sont dans UserServiceImpl.
 */
public class UserFormValidatorImpl implements UserFormValidator {

    private static final String LOGIN = "[a-zA-Z0-9._-]{3,50}";

    @Override
    public Map<String, String> valider(UserCreateRequest r, TypeRole roleChoisi) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("formulaire", "Le formulaire est vide.");
            return erreurs;
        }
        validerChampsCommuns(erreurs, r.nom(), r.prenom(), r.login(), r.telephone(), r.idRole(), r.idCabinet(), roleChoisi);
        // À la création, le mot de passe est obligatoire.
        ReglesSaisie.obligatoire(erreurs, "motDePasse", r.motDePasse(), "Le mot de passe");
        if (!erreurs.containsKey("motDePasse")) {
            validerMotDePasse(erreurs, r.motDePasse());
        }
        validerMedecin(erreurs, roleChoisi, r.specialite(), r.numeroOrdre());
        return erreurs;
    }

    @Override
    public Map<String, String> valider(UserUpdateRequest r, TypeRole roleChoisi) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("formulaire", "Le formulaire est vide.");
            return erreurs;
        }
        if (r.idUser() == null) {
            erreurs.put("formulaire", "Aucun compte sélectionné.");
        }
        validerChampsCommuns(erreurs, r.nom(), r.prenom(), r.login(), r.telephone(), r.idRole(), r.idCabinet(), roleChoisi);
        // En modification, le mot de passe est facultatif : vide = inchangé.
        if (!ReglesSaisie.estVide(r.nouveauMotDePasse())) {
            validerMotDePasse(erreurs, r.nouveauMotDePasse());
        }
        validerMedecin(erreurs, roleChoisi, r.specialite(), r.numeroOrdre());
        return erreurs;
    }

    private void validerChampsCommuns(Map<String, String> erreurs, String nom, String prenom,
                                      String login, String telephone, Long idRole, Long idCabinet,
                                      TypeRole roleChoisi) {
        ReglesSaisie.nomPropre(erreurs, "nom", nom, "Le nom");
        ReglesSaisie.nomPropre(erreurs, "prenom", prenom, "Le prénom");
        ReglesSaisie.obligatoire(erreurs, "login", login, "Le login");
        if (!erreurs.containsKey("login") && !login.trim().matches(LOGIN)) {
            erreurs.put("login", "Login invalide : 3 à 50 caractères (lettres, chiffres, point, tiret).");
        }
        ReglesSaisie.telephoneFacultatif(erreurs, "telephone", telephone);
        // CA-03 : chaque compte possède exactement un rôle.
        if (idRole == null) {
            erreurs.put("role", "Le rôle est obligatoire.");
        }
        // Plusieurs cabinets : la secrétaire et le médecin travaillent dans un cabinet.
        // L'administrateur gère toute l'application (tous les cabinets) : il n'en a pas.
        if (idCabinet == null && roleChoisi != TypeRole.ADMINISTRATEUR) {
            erreurs.put("cabinet", "Le cabinet est obligatoire.");
        }
    }

    /** Au moins 8 caractères, avec au moins une lettre et un chiffre (règle commune de ReglesSaisie). */
    private void validerMotDePasse(Map<String, String> erreurs, String motDePasse) {
        ReglesSaisie.motDePasse(erreurs, "motDePasse", motDePasse);
    }

    /** Spécialité et numéro d'ordre obligatoires seulement pour un médecin. */
    private void validerMedecin(Map<String, String> erreurs, TypeRole role, String specialite, String numeroOrdre) {
        if (role != TypeRole.MEDECIN) {
            return;
        }
        ReglesSaisie.obligatoire(erreurs, "specialite", specialite, "La spécialité");
        ReglesSaisie.longueurMax(erreurs, "specialite", specialite, 50, "La spécialité");
        ReglesSaisie.obligatoire(erreurs, "numeroOrdre", numeroOrdre, "Le numéro d'ordre");
        ReglesSaisie.longueurMax(erreurs, "numeroOrdre", numeroOrdre, 30, "Le numéro d'ordre");
    }
}
