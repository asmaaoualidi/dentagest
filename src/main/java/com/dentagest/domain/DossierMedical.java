package com.dentagest.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DossierMedical {

    private Long idDossier;
    private Long idPatient;
    private LocalDate dateCreation;
    private String observations;
    /** BF-09 : médecin traitant (identifiant du compte médecin), ou null s'il n'est pas encore choisi. */
    private Long idMedecinTraitant;
    /** Cabinet qui gère le dossier (celui de l'utilisateur qui a créé le patient). */
    private Long idCabinet;
}
