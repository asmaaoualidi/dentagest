package com.dentagest.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Patient du cabinet (BF-07). Le CIN est unique. */
@Data @NoArgsConstructor @AllArgsConstructor
public class Patient {
    private Long idPatient;
    private String cin;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private Sexe sexe;
    private String telephone;
    private String adresse;

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
