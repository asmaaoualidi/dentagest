package com.dentagest.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Médicament du catalogue (BF-21). */
@Data @NoArgsConstructor @AllArgsConstructor
public class Medicament {
    private Long idMedicament;
    private String nom;
    private String forme;
    private String dosage;
}