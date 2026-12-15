package com.dentagest.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.dentagest.domain.StatutFacture;
import com.dentagest.domain.StatutSituation;
import com.dentagest.exceptions.FinanceException;
import java.math.BigDecimal;
import org.junit.Test;

/** Règles de gestion du module Finances (RG-07, RG-08, RG-09) avec les exemples du cahier des charges. */
public class FinanceRulesTest {

    private static BigDecimal md(String valeur) {
        return new BigDecimal(valeur);
    }

    // ---------- Exemple du cahier des charges : facture de 800 MAD, 400 MAD payés ----------

    @Test
    public void facture800AvecDeuxCentsPayes_resteQuatreCents() {
        BigDecimal reste = FinanceRules.reste(md("800.00"), md("400.00"));
        assertEquals(md("400.00"), reste);
        assertEquals(StatutFacture.PARTIELLEMENT_PAYEE, FinanceRules.statutFacture(md("800.00"), md("400.00")));
    }

    @Test
    public void facture800AvecQuatreCentsPayes_creditQuatreCentsEtSituationEnCours() {
        BigDecimal credit = FinanceRules.credit(md("800.00"), md("400.00"));
        assertEquals(md("400.00"), credit);
        assertEquals(StatutSituation.EN_COURS, FinanceRules.statutSituation(credit));
    }

    @Test
    public void facturePayeeEnTotalite_statutPayeeEtSituationSoldee() {
        assertEquals(StatutFacture.PAYEE, FinanceRules.statutFacture(md("800.00"), md("800.00")));
        BigDecimal credit = FinanceRules.credit(md("800.00"), md("800.00"));
        assertEquals(md("0.00"), credit);
        assertEquals(StatutSituation.SOLDEE, FinanceRules.statutSituation(credit));
    }

    @Test
    public void factureSansPaiement_statutNonPayee() {
        assertEquals(StatutFacture.NON_PAYEE, FinanceRules.statutFacture(md("800.00"), md("0.00")));
    }

    // ---------- RG-07 : un paiement ne dépasse jamais le reste à payer ----------

    @Test
    public void paiementEgalAuReste_estAccepte() {
        FinanceRules.verifierPaiement(md("400.00"), md("400.00"));
    }

    @Test
    public void paiementInferieurAuReste_estAccepte() {
        FinanceRules.verifierPaiement(md("100.00"), md("400.00"));
    }

    @Test
    public void paiementSuperieurAuReste_estRefuse() {
        try {
            FinanceRules.verifierPaiement(md("500.00"), md("400.00"));
            fail("Un paiement supérieur au reste doit être refusé.");
        } catch (FinanceException e) {
            assertTrue(e.getMessage().contains("dépasse le reste"));
        }
    }

    @Test
    public void paiementNulOuNegatif_estRefuse() {
        for (String montant : new String[]{"0", "0.00", "-50"}) {
            try {
                FinanceRules.verifierPaiement(md(montant), md("400.00"));
                fail("Le montant " + montant + " doit être refusé.");
            } catch (FinanceException e) {
                assertTrue(e.getMessage().contains("strictement positif"));
            }
        }
    }

    @Test
    public void paiementSansMontant_estRefuse() {
        try {
            FinanceRules.verifierPaiement(null, md("400.00"));
            fail("Un paiement sans montant doit être refusé.");
        } catch (FinanceException e) {
            assertTrue(e.getMessage().contains("strictement positif"));
        }
    }

    // ---------- RG-09 : solde de la caisse = ouverture + entrées - sorties ----------

    @Test
    public void caisseExempleDuCahierDesCharges_18900Moins6450Egale12450() {
        BigDecimal solde = FinanceRules.soldeCaisse(md("0"), md("18900.00"), md("6450.00"));
        assertEquals(md("12450.00"), solde);
    }

    @Test
    public void caisseAvecSoldeOuverture_estAjouteAuxEntrees() {
        assertEquals(md("1300.00"), FinanceRules.soldeCaisse(md("1000.00"), md("500.00"), md("200.00")));
    }

    @Test
    public void caisseDesDonneesDeTest_800Moins400Egale400() {
        // Données de test : 800 MAD de paiements encaissés (300 + 200 + 300) moins 400 MAD de dépenses (250 + 150).
        assertEquals(md("400.00"), FinanceRules.soldeCaisse(md("0"), md("800.00"), md("400.00")));
    }

    // ---------- Montants et numéro de facture ----------

    @Test
    public void montantPositif_estAccepte() {
        FinanceRules.verifierMontantPositif(md("0.01"), "Le montant");
    }

    @Test
    public void montantNul_estRefuseAvecLeNomDuChamp() {
        try {
            FinanceRules.verifierMontantPositif(md("0"), "Le montant de la dépense");
            fail("Un montant nul doit être refusé.");
        } catch (FinanceException e) {
            assertTrue(e.getMessage().startsWith("Le montant de la dépense"));
        }
    }

    @Test
    public void arrondi_deuxDecimales() {
        assertEquals(md("10.57"), FinanceRules.arrondir(md("10.5666")));
    }

    @Test
    public void numeroDeFacture_formatEtSequence() {
        assertEquals("FAC-2026-0142", FinanceRules.numeroFacture(2026, 142));
        assertEquals("FAC-2026-0001", FinanceRules.numeroFacture(2026, 1));
        assertEquals(142, FinanceRules.sequenceDepuis("FAC-2026-0142"));
    }
}
