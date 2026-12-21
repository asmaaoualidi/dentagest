package com.dentagest.dto.dossier;

/** Un médecin proposé dans la liste « Médecin traitant » (BF-09). */
public record MedecinChoixDto(Long idMedecin, String nomComplet, String specialite) {

    @Override
    public String toString() {
        return "Dr " + nomComplet + (specialite == null || specialite.isBlank() ? "" : " – " + specialite);
    }
}
