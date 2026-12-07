package com.dentagest.dto.cabinet;

/** Données saisies dans le formulaire d'un cabinet (BF-05). */
public record CabinetRequest(
        String nom,
        String adresse,
        String telephone,
        String email,
        String ice) {
}
