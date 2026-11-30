package com.dentagest.service.impl;

import com.dentagest.domain.Charge;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.repository.api.ChargeRepo;
import com.dentagest.service.api.ChargeService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Tx;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ChargeServiceImpl implements ChargeService {

    private final ChargeRepo chargeRepo;

    /** Une charge est rattachée au cabinet et a un montant prévu positif. */
    @Override
    public Charge creer(String role, String nom, String type, BigDecimal montantPrevu, String periodicite,
                        Long idCabinet) {
        AccessControl.exiger(role, Action.GERER_CHARGES);
        Charge brouillon = valider(Charge.builder().nom(nom).type(type).montantPrevu(montantPrevu)
                .periodicite(periodicite).idCabinet(idCabinet).build());
        return Tx.execute(() -> chargeRepo.save(brouillon));
    }

    @Override
    public Charge modifier(String role, Charge charge) {
        AccessControl.exiger(role, Action.GERER_CHARGES);
        Charge valide = valider(charge);
        return Tx.execute(() -> {
            if (chargeRepo.findById(valide.getIdCharge()) == null) {
                throw new FinanceException("Charge introuvable.");
            }
            chargeRepo.update(valide);
            return chargeRepo.findById(valide.getIdCharge());
        });
    }

    @Override
    public List<Charge> lister(String role, Long idCabinet) {
        AccessControl.exiger(role, Action.GERER_CHARGES);
        return Tx.execute(() -> chargeRepo.findByCabinet(idCabinet));
    }

    private static Charge valider(Charge c) {
        if (c.getNom() == null || c.getNom().isBlank()) {
            throw new FinanceException("Le nom de la charge est obligatoire.");
        }
        if (c.getType() == null || c.getType().isBlank()) {
            throw new FinanceException("Le type de la charge est obligatoire.");
        }
        if (c.getPeriodicite() == null || c.getPeriodicite().isBlank()) {
            throw new FinanceException("La périodicité de la charge est obligatoire.");
        }
        FinanceRules.verifierMontantPositif(c.getMontantPrevu(), "Le montant prévu");
        c.setNom(c.getNom().trim());
        c.setType(c.getType().trim());
        c.setPeriodicite(c.getPeriodicite().trim());
        c.setMontantPrevu(FinanceRules.arrondir(c.getMontantPrevu()));
        return c;
    }
}
