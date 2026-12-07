package com.dentagest.dto.utilisateur;

import com.dentagest.domain.StatutCompte;
import com.dentagest.domain.TypeRole;

/**
 * Compte tel qu'il est affiché à l'écran.
 * Il ne contient jamais le mot de passe, même haché.
 */
public record UserDto(
        Long idUser,
        String nom,
        String prenom,
        String login,
        String telephone,
        StatutCompte statut,
        Long idRole,
        TypeRole role,
        Long idCabinet,
        String nomCabinet,
        String specialite,
        String numeroOrdre) {

    public String nomComplet() {
        return prenom + " " + nom;
    }

    public boolean estMedecin() {
        return role == TypeRole.MEDECIN;
    }
}
