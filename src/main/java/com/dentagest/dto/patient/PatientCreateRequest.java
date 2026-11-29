package com.dentagest.dto.patient;

import com.dentagest.domain.Sexe;
import java.time.LocalDate;

/** Données saisies dans le formulaire « Nouveau patient » (BF-07). */
public record PatientCreateRequest(
        String cin,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        Sexe sexe,
        String telephone,
        String adresse) {
}
