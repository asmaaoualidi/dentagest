package com.dentagest.util;

import com.dentagest.domain.StatutFacture;
import com.dentagest.domain.StatutSituation;
import com.dentagest.exceptions.FinanceException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FinanceRules {

    private FinanceRules() {
    }

    public static BigDecimal arrondir(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    public static void verifierMontantPositif(BigDecimal montant, String champ) {
        if (montant == null || montant.signum() <= 0) {
            throw new FinanceException(champ + " doit être strictement positif.");
        }
    }

    public static BigDecimal reste(BigDecimal montantFacture, BigDecimal totalPaye) {
        return arrondir(montantFacture.subtract(totalPaye));
    }

    /** RG-07 : un paiement est refusé s'il est nul, négatif ou s'il dépasse le reste à payer. */
    public static void verifierPaiement(BigDecimal montantPaiement, BigDecimal reste) {
        verifierMontantPositif(montantPaiement, "Le montant du paiement");
        if (montantPaiement.compareTo(reste) > 0) {
            throw new FinanceException("Le paiement (" + montantPaiement + " MAD) dépasse le reste à payer ("
                    + reste + " MAD).");
        }
    }

    public static StatutFacture statutFacture(BigDecimal montantFacture, BigDecimal totalPaye) {
        if (totalPaye.signum() <= 0) {
            return StatutFacture.NON_PAYEE;
        }
        return totalPaye.compareTo(montantFacture) >= 0
                ? StatutFacture.PAYEE : StatutFacture.PARTIELLEMENT_PAYEE;
    }

    /** RG-08 : crédit = montant total facturé - montant payé. */
    public static BigDecimal credit(BigDecimal montantTotal, BigDecimal montantPaye) {
        return arrondir(montantTotal.subtract(montantPaye));
    }

    public static StatutSituation statutSituation(BigDecimal credit) {
        return credit.signum() == 0 ? StatutSituation.SOLDEE : StatutSituation.EN_COURS;
    }

    /** RG-09 : solde = ouverture + entrées - sorties. */
    public static BigDecimal soldeCaisse(BigDecimal ouverture, BigDecimal entrees, BigDecimal sorties) {
        return arrondir(ouverture.add(entrees).subtract(sorties));
    }

    /** Numéro de facture de la forme FAC-2026-0142. */
    public static String numeroFacture(int annee, int sequence) {
        return String.format("FAC-%d-%04d", annee, sequence);
    }

    public static int sequenceDepuis(String numero) {
        return Integer.parseInt(numero.substring(numero.lastIndexOf('-') + 1));
    }
}
