package com.dentagest.ui;

import com.dentagest.config.ApplicationContext;
import com.dentagest.ui.controller.CaisseController;
import com.dentagest.ui.controller.ChargesDepensesController;
import com.dentagest.ui.view.CaissePanel;
import com.dentagest.ui.view.ChargesDepensesPanel;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** Lanceur de test des écrans de l'administrateur (sera remplacé par la fenêtre principale du groupe). */
public class FinanceLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var ctx = ApplicationContext.getInstance();
            String role = "Administrateur";

            CaissePanel caissePanel = new CaissePanel();
            CaisseController caisse = new CaisseController(caissePanel, ctx.caisseService(), role);

            ChargesDepensesPanel chargesPanel = new ChargesDepensesPanel();
            ChargesDepensesController charges =
                    new ChargesDepensesController(chargesPanel, ctx.chargeService(), ctx.depenseService(), role);

            JTabbedPane menu = new JTabbedPane();
            menu.addTab("Caisse", caissePanel);
            menu.addTab("Charges et dépenses", chargesPanel);
            // La caisse se recharge chaque fois qu'on revient sur son onglet
            menu.addChangeListener(e -> {
                if (menu.getSelectedComponent() == caissePanel) {
                    caisse.charger();
                }
            });

            caisse.charger();
            charges.charger();

            JFrame fenetre = new JFrame("DentaGest - Finances (administrateur)");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(menu);
            fenetre.setSize(900, 580);
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
