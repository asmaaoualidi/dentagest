package com.dentagest.service.impl;

import com.dentagest.domain.Caisse;
import com.dentagest.dto.ResumeCaisseDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.repository.api.DepenseRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.service.api.CaisseService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Tx;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CaisseServiceImpl implements CaisseService {

    private final CaisseRepo caisseRepo;
    private final PaiementRepo paiementRepo;
    private final DepenseRepo depenseRepo;

    /** Solde, entrées (paiements), sorties (dépenses) et journal. */
    @Override
    public ResumeCaisseDto consulter(String role) {
        AccessControl.exiger(role, Action.CONSULTER_CAISSE);
        return Tx.execute(() -> {
            Caisse caisse = caisseRepo.findOuverte();
            if (caisse == null) {
                throw new FinanceException("Aucune caisse ouverte pour ce cabinet.");
            }
            BigDecimal entrees = paiementRepo.totalEntrees(caisse.getIdCaisse());
            BigDecimal sorties = depenseRepo.totalSorties(caisse.getIdCaisse());
            BigDecimal calcule = FinanceRules.soldeCaisse(BigDecimal.ZERO, entrees, sorties);
            return new ResumeCaisseDto(caisse, entrees, sorties, calcule,
                    calcule.compareTo(caisse.getSolde()) == 0, caisseRepo.journal(caisse.getIdCaisse()));
        });
    }
}
