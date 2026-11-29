package com.dentagest.dto.cabinet;

import java.util.ArrayList;
import java.util.List;

/**
 * En-tête des documents PDF : factures, ordonnances, certificats (BF-06, CA-06).
 * Fourni par CabinetService.getEnTeteDocuments() à Asmaa (ordonnances, certificats) et Maryam (factures).
 */
public record EnTeteDocumentDto(
        String nom,
        String adresse,
        String telephone,
        String email,
        String ice) {

    /** Les lignes à imprimer sous le nom du cabinet, dans l'ordre. */
    public List<String> lignes() {
        List<String> lignes = new ArrayList<>();
        lignes.add(adresse);
        String contact = "Tél. : " + telephone;
        if (email != null && !email.isBlank()) {
            contact = contact + "  •  " + email;
        }
        lignes.add(contact);
        lignes.add("ICE : " + ice);
        return lignes;
    }
}
