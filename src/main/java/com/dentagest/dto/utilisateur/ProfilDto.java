package com.dentagest.dto.utilisateur;

/** Profil de l'utilisateur connecté (comme getCurrentProfile dans le code du professeur). */
public record ProfilDto(String login, String nom, String prenom, String telephone, String role) {
}
