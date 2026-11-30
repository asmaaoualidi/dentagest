package com.dentagest.dto.utilisateur;

/**
 * Données saisies dans le formulaire « Nouvel utilisateur ».
 * specialite et numeroOrdre ne servent que si le rôle choisi est MEDECIN.
 */
public record UserCreateRequest(
        String nom,
        String prenom,
        String login,
        String motDePasse,
        String telephone,
        Long idRole,
        String specialite,
        String numeroOrdre) {
}
