package com.dentagest.dto.cabinet;

/** Données saisies dans l'écran Cabinet (BF-05). */
public record CabinetRequest(
        String nom,
        String adresse,
        String telephone,
        String email,
        String ice) {
}
