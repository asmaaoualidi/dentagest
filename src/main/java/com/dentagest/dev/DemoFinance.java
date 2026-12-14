package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.config.DatabaseConnection;
import com.dentagest.domain.Charge;
import com.dentagest.domain.Facture;
import com.dentagest.domain.ModePaiement;
import com.dentagest.dto.ResumeCaisseDto;
import com.dentagest.dto.SituationDetailDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.CaisseService;
import com.dentagest.service.api.ChargeService;
import com.dentagest.service.api.DepenseService;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.PaiementService;
import com.dentagest.service.api.SituationFinanciereService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;

public class DemoFinance {

    public static void main(String[] args) {
        remettreAZero();

        var ctx = ApplicationContext.getInstance();
        FactureService factureService = ctx.factureService();
        PaiementService paiementService = ctx.paiementService();
        SituationFinanciereService situationService = ctx.situationService();
        ChargeService chargeService = ctx.chargeService();
        DepenseService depenseService = ctx.depenseService();
        CaisseService caisseService = ctx.caisseService();

        String secretaire = "Secrétaire";
        String admin = "Administrateur";

        // 1. Facture de la consultation 1 (300 + 500 = 800 MAD)
        Facture f = factureService.creerDepuisConsultation(secretaire, 1L);
        System.out.println("1. Facture " + f.getNumero() + " : " + f.getMontant() + " MAD (" + f.getStatut() + ")");

        // 2. Paiement partiel de 400 MAD
        paiementService.enregistrer(secretaire, f.getIdFacture(), new BigDecimal("400"), ModePaiement.ESPECES);
        System.out.println("2. Reste à payer après 400 MAD : "
                + paiementService.resteAPayer(secretaire, f.getIdFacture()) + " MAD");

        // 3. Un paiement de 500 MAD dépasse le reste : il doit être refusé
        try {
            paiementService.enregistrer(secretaire, f.getIdFacture(), new BigDecimal("500"), ModePaiement.CARTE);
            System.out.println("3. ERREUR : le paiement de 500 MAD aurait dû être refusé !");
        } catch (FinanceException e) {
            System.out.println("3. Refusé comme prévu : " + e.getMessage());
        }

        // 4. Situation financière
        SituationDetailDto detail = situationService.consulter(secretaire, 1L);
        System.out.println("4. Situation : total " + detail.getSituation().getMontantTotal()
                + ", payé " + detail.getSituation().getMontantPaye()
                + ", crédit " + detail.getSituation().getCredit()
                + " (" + detail.getSituation().getStatut() + ")");

        // 5. On paie le reste
        paiementService.enregistrer(secretaire, f.getIdFacture(), new BigDecimal("400"), ModePaiement.CARTE);
        System.out.println("5. Facture après le 2e paiement : "
                + factureService.trouver(secretaire, f.getIdFacture()).getStatut());

        // 6. Charge + dépense de loyer de 3 500 MAD
        Charge loyer = chargeService.creer(admin, "Loyer", "Local", new BigDecimal("3500"), "MENSUELLE", 1L);
        depenseService.enregistrer(admin, loyer.getIdCharge(), LocalDate.now(), new BigDecimal("3500"),
                "Loyer", ModePaiement.VIREMENT);

        // 7. Caisse
        ResumeCaisseDto caisse = caisseService.consulter(admin);
        System.out.println("6. Caisse : solde " + caisse.getCaisse().getSolde()
                + " | entrées " + caisse.getEntrees()
                + " | sorties " + caisse.getSorties()
                + " | cohérente : " + caisse.isCoherent());
        caisse.getJournal().forEach(m ->
                System.out.println("   - " + m.getType() + " " + m.getMontant() + " : " + m.getLibelle()));
    }

    /** Test seulement : vide les tables financières pour pouvoir relancer le programme. */
    private static void remettreAZero() {
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String t : new String[]{"Depense", "Charge", "Paiement", "Facture", "SituationFinanciere"}) {
                st.execute("TRUNCATE TABLE " + t);
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
            st.execute("UPDATE Caisse SET solde = 0.00 WHERE id = 1");
        } catch (Exception e) {
            throw new RuntimeException("Remise à zéro impossible : " + e.getMessage(), e);
        }
    }
}