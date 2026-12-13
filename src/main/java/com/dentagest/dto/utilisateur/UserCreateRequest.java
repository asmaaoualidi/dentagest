package com.dentagest.dto.utilisateur;

/**
 * Données saisies dans le formulaire « Nouvel utilisateur ».
 * specialite et numeroOrdre ne servent que si le rôle choisi est MEDECIN.
 * idCabinet : cabinet dans lequel travaille l'utilisateur (plusieurs cabinets possibles).
 */
public record UserCreateRequest(
        String nom,
        String prenom,
        String login,
        String motDePasse,
        String telephone,
        Long idRole,
        Long idCabinet,
        String specialite,
        String numeroOrdre) {
}
