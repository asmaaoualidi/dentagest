package com.dentagest.ui;

import com.dentagest.config.ApplicationContext;
import com.dentagest.ui.controller.FacturePaiementController;
import com.dentagest.ui.controller.SituationFinanciereController;
import com.dentagest.ui.view.FacturePaiementPanel;
import com.dentagest.ui.view.SituationFinancierePanel;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** Lanceur de test des écrans de la secrétaire (sera remplacé par la fenêtre principale du groupe). */
public class SecretaireLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var ctx = ApplicationContext.getInstance();
            String role = "Secrétaire";

            // Onglet 1 : Facture et paiement (E-04)
            FacturePaiementPanel facturePanel = new FacturePaiementPanel();
            new FacturePaiementController(facturePanel,
                    ctx.factureService(), ctx.paiementService(), role);

            // Onglet 2 : Situation financière
            SituationFinancierePanel situationPanel = new SituationFinancierePanel();
            new SituationFinanciereController(situationPanel, ctx.situationService(), role);

            JTabbedPane menu = new JTabbedPane();
            menu.addTab("Facture et paiement", facturePanel);
            menu.addTab("Situation financière", situationPanel);

            JFrame fenetre = new JFrame("DentaGest - Finances (secrétaire)");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(menu);
            fenetre.setSize(1000, 700);
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}