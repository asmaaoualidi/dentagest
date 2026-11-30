package com.dentagest.dto.patient;

import com.dentagest.domain.Sexe;
import java.time.LocalDate;

/** Patient tel qu'il est affiché dans la liste et la fiche (E-02). */
public record PatientDto(
        Long idPatient,
        String cin,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        Sexe sexe,
        String telephone,
        String adresse) {

    public String nomComplet() {
        return prenom + " " + nom;
    }
}
