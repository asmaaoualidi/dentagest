package com.dentagest.repository.api;

import com.dentagest.domain.Facture;
import com.dentagest.domain.StatutFacture;
import java.math.BigDecimal;
import java.util.List;

public interface FactureRepo extends CrudRepo<Facture, Long> {
    Facture findByConsultation(Long idConsultation);
    Facture findByIdForUpdate(Long idFacture);
    List<Facture> findBySituation(Long idSituation);
    void updateStatut(Long idFacture, StatutFacture statut);
    BigDecimal totalFacture(Long idSituation);
    int prochaineSequence(int annee);
}