package com.dentagest.repository.api;


import com.dentagest.domain.SituationFinanciere;
import com.dentagest.domain.StatutSituation;
import java.math.BigDecimal;

public interface SituationFinanciereRepo extends CrudRepo<SituationFinanciere, Long> {
    SituationFinanciere findByDossier(Long idDossier);
    SituationFinanciere findOrCreate(Long idDossier);
    void updateMontants(Long idSituation, BigDecimal total, BigDecimal paye, BigDecimal credit,
                        StatutSituation statut);
}
