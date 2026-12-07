package com.dentagest;


import com.dentagest.config.ApplicationContext;
import com.dentagest.ui.FenetrePrincipale;
import com.dentagest.ui.Theme;
import com.dentagest.ui.controller.CaisseController;
import com.dentagest.ui.controller.ChargesDepensesController;
import com.dentagest.ui.controller.FacturePaiementController;
import com.dentagest.ui.view.*;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Point d'entrée de DentaGest : une seule fenêtre, le menu dépend du rôle. */
public class DentaGestApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.appliquer();

            // Provisoire : sera remplacé par l'écran de connexion du Module 1
            String[] choix = {"Administrateur", "Secrétaire", "Tous les écrans (test)"};
            int c = JOptionPane.showOptionDialog(null, "Se connecter en tant que :", "DentaGest",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choix, choix[0]);
            if (c < 0) {
                System.exit(0);
            }
            boolean secretaire = (c == 1 || c == 2);
            boolean admin = (c == 0 || c == 2);

            var ctx = ApplicationContext.getInstance();
            FenetrePrincipale fenetre = new FenetrePrincipale(choix[c]);

            // ---- Module 2 : AgendaPanel

            if (secretaire) {

                // Gestion des rendez-vous
                AgendaPanel agendaPanel = new AgendaPanel();

                fenetre.ajouterEcran(
                        "Agenda",
                        agendaPanel,
                        agendaPanel::chargerRendezVous
                );

                // Gestion du dossier médical et des antécédents
                DossierMedicalPanel dossierPanel = new DossierMedicalPanel();

                fenetre.ajouterEcran(
                        "Dossier médical",
                        dossierPanel,
                        dossierPanel::charger
                );


            }
            // Module 2 : Dossier médical et antécédents
            DossierMedicalPanel dossierPanel = new DossierMedicalPanel();

            fenetre.ajouterEcran(
                    "Dossier médical",
                    dossierPanel,
                    dossierPanel::charger
            );

            // ---- Module 4 : Finances
            if (secretaire) {

                FacturePaiementPanel facturePanel = new FacturePaiementPanel();
                new FacturePaiementController(facturePanel, ctx.factureService(), ctx.paiementService(),
                        "Secrétaire");
                fenetre.ajouterEcran("Factures et paiements", facturePanel, null);
            }
            if (admin) {
                ChargesDepensesPanel chargesPanel = new ChargesDepensesPanel();
                ChargesDepensesController charges = new ChargesDepensesController(chargesPanel,
                        ctx.chargeService(), ctx.depenseService(), "Administrateur");
                fenetre.ajouterEcran("Charges et dépenses", chargesPanel, charges::charger);

                CaissePanel caissePanel = new CaissePanel();
                CaisseController caisse = new CaisseController(caissePanel, ctx.caisseService(), "Administrateur");
                fenetre.ajouterEcran("Caisse", caissePanel, caisse::charger);
            }

            // ---- Les modules 1, 2 et 3 de tes amis s'ajouteront ici, par exemple :
            // fenetre.ajouterEcran("Patients", patientsPanel, patientsController::charger);

            CalendrierPanel calendrierPanel = new CalendrierPanel();

            fenetre.ajouterEcran(
                    "Calendrier",
                    calendrierPanel,
                    calendrierPanel::afficherCalendrier
            );

            fenetre.afficher();
        });
    }
}