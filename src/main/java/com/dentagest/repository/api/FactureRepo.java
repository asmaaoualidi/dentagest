package com.dentagest.repository.api;

import com.dentagest.domain.Facture;
import com.dentagest.domain.StatutFacture;
import com.dentagest.dto.facture.ConsultationFacturableDto;
import java.math.BigDecimal;
import java.util.List;

public interface FactureRepo extends CrudRepo<Facture, Long> {
    Facture findByConsultation(Long idConsultation);
    Facture findByIdForUpdate(Long idFacture);
    List<Facture> findBySituation(Long idSituation);
    /** Factures d'un patient, via la situation financière de son dossier médical. */
    List<Facture> findByDossier(Long idDossier);
    /** Consultations du dossier sans facture et avec au moins un acte (aucune donnée médicale lue). */
    List<ConsultationFacturableDto> findConsultationsAFacturer(Long idDossier);
    void updateStatut(Long idFacture, StatutFacture statut);
    BigDecimal totalFacture(Long idSituation);
    int prochaineSequence(int annee);
}
