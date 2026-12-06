package com.dentagest.service.impl;


import com.dentagest.domain.SituationFinanciere;
import com.dentagest.dto.SituationDetailDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.repository.api.SituationFinanciereRepo;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Tx;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SituationFinanciereServiceImpl implements SituationFinanciereService {

    private final SituationFinanciereRepo situationRepo;
    private final FactureRepo factureRepo;
    private final PaiementRepo paiementRepo;

    @Override
    public SituationDetailDto consulter(String role, Long idDossier) {
        AccessControl.exiger(role, Action.CONSULTER_SITUATION);
        return Tx.execute(() -> {
            SituationFinanciere s = situationRepo.findByDossier(idDossier);
            if (s == null) {
                throw new FinanceException("Aucune facture n'a encore été établie pour ce dossier.");
            }
            return new SituationDetailDto(s,
                    factureRepo.findBySituation(s.getIdSituation()),
                    paiementRepo.findBySituation(s.getIdSituation()));
        });
    }

    /** RG-08 : crédit = montant total facturé - montant payé. */
    @Override
    public void recalculer(Long idSituation) {
        Tx.execute(() -> {
            BigDecimal total = factureRepo.totalFacture(idSituation);
            BigDecimal paye = paiementRepo.totalPayeSituation(idSituation);
            BigDecimal credit = FinanceRules.credit(total, paye);
            situationRepo.updateMontants(idSituation, total, paye, credit, FinanceRules.statutSituation(credit));
            return null;
        });
    }
}
