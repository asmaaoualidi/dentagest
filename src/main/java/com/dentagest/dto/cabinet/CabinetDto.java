package com.dentagest.dto.cabinet;

/** Cabinet affiché à l'écran (tableau des cabinets, liste déroulante du formulaire utilisateur). */
public record CabinetDto(
        Long idCabinet,
        String nom,
        String adresse,
        String telephone,
        String email,
        String ice) {

    /** Texte affiché dans une liste déroulante. */
    @Override
    public String toString() {
        return nom;
    }
}
