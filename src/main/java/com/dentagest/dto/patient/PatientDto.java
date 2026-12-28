package com.dentagest.dto.patient;

import com.dentagest.domain.Sexe;
import java.time.LocalDate;

/**
 * Patient tel qu'il est affiché dans la liste et la fiche (E-02).
 * nomMedecinTraitant : « Dr Nom Prénom », ou null s'il n'y a pas encore de médecin traitant.
 */
public record PatientDto(
        Long idPatient,
        String cin,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        Sexe sexe,
        String telephone,
        String adresse,
        String nomMedecinTraitant) {

    /** Sans médecin traitant (fiche seule). */
    public PatientDto(Long idPatient, String cin, String nom, String prenom, LocalDate dateNaissance, Sexe sexe,
                      String telephone, String adresse) {
        this(idPatient, cin, nom, prenom, dateNaissance, sexe, telephone, adresse, null);
    }

    public String nomComplet() {
        return prenom + " " + nom;
    }
}
