package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Ligne d'une ordonnance : un médicament et une quantité strictement positive (BF-20). */
@Data @NoArgsConstructor @AllArgsConstructor
public class Prescription {
    private Long idPrescription;
    private Long idOrdonnance;
    private Long idMedicament;
    private String nomMedicament;
    private int quantite;
    private String posologie;
}