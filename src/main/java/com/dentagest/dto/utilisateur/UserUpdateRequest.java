package com.dentagest.dto.utilisateur;

/**
 * Données saisies dans le formulaire « Modifier l'utilisateur ».
 * nouveauMotDePasse vide = le mot de passe actuel est conservé.
 */
public record UserUpdateRequest(
        Long idUser,
        String nom,
        String prenom,
        String login,
        String nouveauMotDePasse,
        String telephone,
        Long idRole,
        Long idCabinet,
        String specialite,
        String numeroOrdre) {
}
