package com.dentagest.service.api;

import com.dentagest.domain.Facture;

public interface FactureService {
    /** Une consultation génère au plus une facture (RG-06). */
    Facture creerDepuisConsultation(String role, Long idConsultation);
    Facture trouver(String role, Long idFacture);
    /** Annulation (pas de suppression) ; refusée si un paiement existe. */
    void annuler(String role, Long idFacture);
}
