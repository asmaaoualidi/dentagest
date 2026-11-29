package com.dentagest.dto.patient;

import com.dentagest.domain.Sexe;
import java.time.LocalDate;

/** Données saisies dans le formulaire « Modifier le patient » (BF-07). */
public record PatientUpdateRequest(
        Long idPatient,
        String cin,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        Sexe sexe,
        String telephone,
        String adresse) {
}
