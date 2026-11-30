package com.dentagest.dto.cabinet;

/** Informations du cabinet affichées à l'écran. */
public record CabinetDto(
        Long idCabinet,
        String nom,
        String adresse,
        String telephone,
        String email,
        String ice) {
}
