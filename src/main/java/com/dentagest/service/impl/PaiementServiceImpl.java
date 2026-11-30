package com.dentagest.service.impl;

import com.dentagest.domain.Caisse;
import com.dentagest.domain.Facture;
import com.dentagest.domain.ModePaiement;
import com.dentagest.domain.Paiement;
import com.dentagest.domain.StatutFacture;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.service.api.PaiementService;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Tx;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class PaiementServiceImpl implements PaiementService {

    private final FactureRepo factureRepo;
    private final PaiementRepo paiementRepo;
    private final CaisseRepo caisseRepo;
    private final SituationFinanciereService situationService;

    /**
     * Une seule transaction : contrôle du montant (RG-07), paiement, statut de la facture,
     * caisse (RG-09) et situation financière (RG-08). Une erreur annule tout.
     */
    @Override
    public Paiement enregistrer(String role, Long idFacture, BigDecimal montant, ModePaiement mode) {
        AccessControl.exiger(role, Action.ENREGISTRER_PAIEMENT);
        if (mode == null) {
            throw new FinanceException("Le mode de paiement est obligatoire.");
        }
        FinanceRules.verifierMontantPositif(montant, "Le montant du paiement");
        BigDecimal montantPaye = FinanceRules.arrondir(montant);

        return Tx.execute(() -> {
            Facture facture = factureRepo.findByIdForUpdate(idFacture);
            if (facture == null) {
                throw new FinanceException("Facture introuvable.");
            }
            if (facture.getStatut() == StatutFacture.ANNULEE) {
                throw new FinanceException("Cette facture est annulée : aucun paiement possible.");
            }
            BigDecimal dejaPaye = paiementRepo.totalPayeFacture(idFacture);
            FinanceRules.verifierPaiement(montantPaye, FinanceRules.reste(facture.getMontant(), dejaPaye));

            Caisse caisse = caisseRepo.findOuverteForUpdate();
            if (caisse == null) {
                throw new FinanceException("Aucune caisse ouverte pour ce cabinet.");
            }
            Paiement paiement = paiementRepo.save(Paiement.builder()
                    .datePaiement(LocalDateTime.now())
                    .montant(montantPaye)
                    .modePaiement(mode)
                    .idFacture(idFacture)
                    .idCaisse(caisse.getIdCaisse())
                    .build());
            factureRepo.updateStatut(idFacture,
                    FinanceRules.statutFacture(facture.getMontant(), dejaPaye.add(montantPaye)));
            caisseRepo.ajouterAuSolde(caisse.getIdCaisse(), montantPaye);
            situationService.recalculer(facture.getIdSituation());
            return paiement;
        });
    }

    @Override
    public List<Paiement> historique(String role, Long idFacture) {
        AccessControl.exiger(role, Action.ENREGISTRER_PAIEMENT);
        return Tx.execute(() -> paiementRepo.findByFacture(idFacture));
    }

    @Override
    public BigDecimal resteAPayer(String role, Long idFacture) {
        AccessControl.exiger(role, Action.ENREGISTRER_PAIEMENT);
        return Tx.execute(() -> {
            Facture f = factureRepo.findById(idFacture);
            if (f == null) {
                throw new FinanceException("Facture introuvable.");
            }
            return FinanceRules.reste(f.getMontant(), paiementRepo.totalPayeFacture(idFacture));
        });
    }
}
