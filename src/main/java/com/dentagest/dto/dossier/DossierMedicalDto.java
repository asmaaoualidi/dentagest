package com.dentagest.dto.dossier;

import java.time.LocalDate;

/**
 * Dossier médical tel qu'il est affiché dans la fenêtre du patient.
 * Pour la secrétaire, observations vaut null : c'est une donnée médicale (BNF-02).
 */
public record DossierMedicalDto(
        Long idDossier,
        Long idPatient,
        LocalDate dateCreation,
        Long idMedecinTraitant,
        String nomMedecinTraitant,
        String observations) {

    /** Numéro lisible du dossier, par exemple DM-2026-00012. */
    public String numero() {
        return "DM-" + dateCreation.getYear() + "-" + String.format("%05d", idDossier);
    }
}
