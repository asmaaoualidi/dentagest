package com.dentagest.service.api;

import com.dentagest.domain.Facture;
import com.dentagest.dto.facture.ConsultationFacturableDto;
import java.util.List;

public interface FactureService {
    /** Une consultation génère au plus une facture (RG-06). */
    Facture creerDepuisConsultation(String role, Long idConsultation);
    Facture trouver(String role, Long idFacture);
    /** Annulation (pas de suppression) ; refusée si un paiement existe. */
    void annuler(String role, Long idFacture);
    /** Factures d'un patient (volet « Factures » du dossier médical). */
    List<Facture> listerParDossier(String role, Long idDossier);
    /** Consultations d'un dossier qui n'ont pas encore de facture. */
    List<ConsultationFacturableDto> consultationsAFacturer(String role, Long idDossier);
}
