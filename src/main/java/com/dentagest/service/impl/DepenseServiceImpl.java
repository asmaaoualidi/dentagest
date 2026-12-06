package com.dentagest.service.impl;

import com.dentagest.domain.Caisse;
import com.dentagest.domain.Depense;
import com.dentagest.domain.ModePaiement;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.repository.api.ChargeRepo;
import com.dentagest.repository.api.DepenseRepo;
import com.dentagest.service.api.DepenseService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Tx;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class DepenseServiceImpl implements DepenseService {

    private final DepenseRepo depenseRepo;
    private final ChargeRepo chargeRepo;
    private final CaisseRepo caisseRepo;

    /** RG-10 : dépense liée à une charge ; RG-09 : elle diminue le solde de la caisse (même transaction). */
    @Override
    public Depense enregistrer(String role, Long idCharge, LocalDate date, BigDecimal montant,
                               String description, ModePaiement mode) {
        AccessControl.exiger(role, Action.ENREGISTRER_DEPENSE);
        if (date == null) {
            throw new FinanceException("La date de la dépense est obligatoire.");
        }
        if (mode == null) {
            throw new FinanceException("Le mode de paiement est obligatoire.");
        }
        FinanceRules.verifierMontantPositif(montant, "Le montant de la dépense");
        BigDecimal montantArrondi = FinanceRules.arrondir(montant);

        return Tx.execute(() -> {
            if (chargeRepo.findById(idCharge) == null) {
                throw new FinanceException("Une dépense doit être rattachée à une charge existante.");
            }
            Caisse caisse = caisseRepo.findOuverteForUpdate();
            if (caisse == null) {
                throw new FinanceException("Aucune caisse ouverte pour ce cabinet.");
            }
            Depense depense = depenseRepo.save(Depense.builder()
                    .dateDepense(date)
                    .montant(montantArrondi)
                    .description(description)
                    .modePaiement(mode)
                    .idCharge(idCharge)
                    .idCaisse(caisse.getIdCaisse())
                    .build());
            caisseRepo.ajouterAuSolde(caisse.getIdCaisse(), montantArrondi.negate());
            return depense;
        });
    }

    @Override
    public List<Depense> lister(String role) {
        AccessControl.exiger(role, Action.ENREGISTRER_DEPENSE);
        return Tx.execute(depenseRepo::findAll);
    }

    @Override
    public List<Depense> listerParCharge(String role, Long idCharge) {
        AccessControl.exiger(role, Action.ENREGISTRER_DEPENSE);
        return Tx.execute(() -> depenseRepo.findByCharge(idCharge));
    }
}