package com.dentagest.dto.catalogue;

/** Création (idMedicament = null) ou modification d'un médicament du catalogue (BF-21). */
public record MedicamentRequest(Long idMedicament, String nom, String forme, String dosage) {
}
