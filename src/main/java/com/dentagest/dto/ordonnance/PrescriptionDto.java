package com.dentagest.dto.ordonnance;

/** Ligne d'ordonnance renvoyée aux écrans et au PDF. */
public record PrescriptionDto(Long idMedicament, String nomMedicament, int quantite, String posologie) {
}
