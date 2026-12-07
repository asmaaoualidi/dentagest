package com.dentagest.dto.catalogue;

/** Médicament du catalogue renvoyé aux écrans (BF-21). */
public record MedicamentDto(Long idMedicament, String nom, String forme, String dosage) {

    /** Texte affiché dans les listes déroulantes : « Amoxicilline - Gélule 500 mg ». */
    public String libelle() {
        StringBuilder texte = new StringBuilder(nom);
        String detail = ((forme == null ? "" : forme) + " " + (dosage == null ? "" : dosage)).trim();
        if (!detail.isEmpty()) {
            texte.append(" - ").append(detail);
        }
        return texte.toString();
    }
}
