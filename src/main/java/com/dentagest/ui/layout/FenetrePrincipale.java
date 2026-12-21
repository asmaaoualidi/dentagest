package com.dentagest.ui.layout;

import com.dentagest.config.ApplicationContext;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.ui.controller.CaisseController;
import com.dentagest.ui.controller.ChargesDepensesController;
import com.dentagest.ui.controller.FacturePaiementController;
import com.dentagest.ui.controller.SituationFinanciereController;
import com.dentagest.ui.view.AgendaPanel;
import com.dentagest.ui.view.CaissePanel;
import com.dentagest.ui.view.CalendrierPanel;
import com.dentagest.ui.view.ChargesDepensesPanel;
import com.dentagest.ui.view.FacturePaiementPanel;
import com.dentagest.ui.view.SituationFinancierePanel;
import java.util.HashMap;
import java.util.Map;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.ui.acte.ActesView;
import com.dentagest.ui.antecedent.AntecedentsView;
import com.dentagest.ui.cabinet.CabinetView;
import com.dentagest.ui.consultation.ConsultationsView;
import com.dentagest.ui.medicament.MedicamentsView;
import com.dentagest.ui.patient.PatientsView;
import com.dentagest.ui.session.ChangerMotDePasseDialog;
import com.dentagest.ui.utilisateur.UtilisateursView;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import com.dentagest.ui.view.DossierMedicalPanel;

/**
 * Fenêtre principale : menu latéral (filtré par rôle) + en-tête + page affichée.
 * Le menu est construit à partir de la matrice des droits : une entrée n'apparaît
 * que si le rôle courant y a accès (BF-04). Le contrôle réel reste fait par les services.
 */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Toutes les pages de l'application, avec le droit nécessaire et le responsable. */
    private static final List<EntreeMenu> TOUTES_LES_PAGES = List.of(
            new EntreeMenu("UTILISATEURS", "Utilisateurs", Droit.COMPTES, true, "Sara Moudnib"),
            new EntreeMenu("CABINET", "Cabinets", Droit.CABINET, true, "Sara Moudnib"),
            new EntreeMenu("PATIENTS", "Patients", Droit.PATIENTS, false, "Sara Moudnib"),
            new EntreeMenu("ANTECEDENTS", "Antécédents", Droit.ANTECEDENTS, true, "Sara Moudnib"),
            new EntreeMenu("DOSSIERS", "Dossiers médicaux", Droit.DOSSIER_MEDICAL, false, "Mohamed Abbad"),
            new EntreeMenu("RENDEZ_VOUS", "Agenda et rendez-vous", Droit.RENDEZ_VOUS, true, "Mohamed Abbad"),
            new EntreeMenu("CONSULTATIONS", "Consultations", Droit.CONSULTATIONS, true, "Asmaa Oualidi"),
            new EntreeMenu("ACTES", "Actes", Droit.CATALOGUE_ACTES, false, "Asmaa Oualidi"),
            new EntreeMenu("MEDICAMENTS", "Médicaments", Droit.CATALOGUE_MEDICAMENTS, false, "Asmaa Oualidi"),
            new EntreeMenu("FACTURES", "Factures", Droit.FACTURES, true, "Maryam Khalfaoui"),
            new EntreeMenu("PAIEMENTS", "Paiements", Droit.PAIEMENTS, true, "Maryam Khalfaoui"),
            new EntreeMenu("SITUATION", "Situation financière", Droit.SITUATION_FINANCIERE, false, "Maryam Khalfaoui"),
            new EntreeMenu("CHARGES", "Charges", Droit.CHARGES_DEPENSES, true, "Maryam Khalfaoui"),
            new EntreeMenu("DEPENSES", "Dépenses", Droit.CHARGES_DEPENSES, true, "Maryam Khalfaoui"),
            new EntreeMenu("CAISSE", "Caisse", Droit.CAISSE, false, "Maryam Khalfaoui"));

    private final ApplicationContext contexte;
    private final CardLayout pages = new CardLayout();
    private final JPanel zonePages = new JPanel(pages);
    private final MenuLateral menu;
    /** Actions de rafraîchissement des pages, lancées à chaque affichage. */
    private final Map<String, Runnable> chargeurs = new HashMap<>();

    public FenetrePrincipale(ApplicationContext contexte, Runnable seDeconnecter) {
        super("DentaGest — Gestion du cabinet dentaire");
        this.contexte = contexte;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setIconImage(imageLogo());

        List<EntreeMenu> autorisees = pagesAutorisees(contexte.getControleAcces());
        menu = new MenuLateral(autorisees, this::afficher);
        zonePages.setBackground(Theme.FOND);
        for (EntreeMenu entree : autorisees) {
            zonePages.add(creerPage(entree), entree.page());
        }

        JPanel droite = new JPanel(new BorderLayout());
        droite.add(new EnTete(
                () -> new ChangerMotDePasseDialog(this, contexte.getAuthController()).setVisible(true),
                () -> {
                    dispose();
                    seDeconnecter.run();
                }), BorderLayout.NORTH);
        droite.add(zonePages, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(menu, BorderLayout.WEST);
        getContentPane().add(droite, BorderLayout.CENTER);

        if (!autorisees.isEmpty()) {
            afficher(autorisees.get(0).page());
        }
        setLocationRelativeTo(null);
    }

    private void afficher(String page) {
        pages.show(zonePages, page);
        menu.activer(page);
        Runnable charger = chargeurs.get(page);
        if (charger != null) {
            charger.run();
        }
    }

    /** Garde seulement les pages que le rôle courant peut ouvrir. */
    private List<EntreeMenu> pagesAutorisees(ControleAcces controle) {
        List<EntreeMenu> resultat = new ArrayList<>();
        for (EntreeMenu entree : TOUTES_LES_PAGES) {
            boolean autorisee = entree.gestionExigee()
                    ? controle.peutGerer(entree.droit())
                    : controle.peutConsulter(entree.droit());
            if (autorisee) {
                resultat.add(entree);
            }
        }
        return resultat;
    }

    /** Écrans déjà développés ; page provisoire pour ceux qui ne sont pas encore prêts. */
    private JComponent creerPage(EntreeMenu entree) {
        switch (entree.page()) {
            case "UTILISATEURS":
                return new UtilisateursView(contexte.getUtilisateurController());
            case "CABINET":
                return new CabinetView(contexte.getCabinetController());
            case "PATIENTS":
                return new PatientsView(
                        contexte.getPatientController(),
                        contexte.getAntecedentController(),
                        contexte.getControleAcces());
            case "ANTECEDENTS":
                return new AntecedentsView(contexte.getAntecedentController());

            case "DOSSIERS": {
                DossierMedicalPanel vue = new DossierMedicalPanel();
                chargeurs.put(entree.page(), vue::charger);
                return vue;
            }

            case "ACTES":
                return new ActesView(contexte.getActController(), contexte.getControleAcces());
            case "MEDICAMENTS":
                return new MedicamentsView(contexte.getMedicamentController(), contexte.getControleAcces());
            case "CONSULTATIONS":
                return new ConsultationsView(contexte);
            case "RENDEZ_VOUS": {
                // Écran de Mohamed : gestion des rendez-vous.
                AgendaPanel vue = new AgendaPanel();
                chargeurs.put(entree.page(), vue::chargerRendezVous);
                return vue;
            }
            case "AGENDA": {
                // Écran de Mohamed : calendrier des rendez-vous.
                CalendrierPanel vue = new CalendrierPanel();
                chargeurs.put(entree.page(), vue::afficherCalendrier);
                return vue;
            }
            case "FACTURES":
            case "PAIEMENTS":
                return pageFacturesPaiements();
            case "SITUATION": {
                SituationFinancierePanel vue = new SituationFinancierePanel();
                new SituationFinanciereController(vue, contexte.situationService(), roleCourant());
                return vue;
            }
            case "CHARGES":
                return pageCharges(entree.page(), ChargesDepensesPanel.Mode.CHARGES);
            case "DEPENSES":
                return pageCharges(entree.page(), ChargesDepensesPanel.Mode.DEPENSES);
            case "CAISSE": {
                CaissePanel vue = new CaissePanel();
                CaisseController controleur = new CaisseController(vue, contexte.caisseService(), roleCourant());
                chargeurs.put(entree.page(), controleur::charger);
                return vue;
            }
            default:
                return new PageEnConstruction(entree);
        }
    }

    /** Rôle de la session en cours, au format attendu par les services du module 4. */
    private String roleCourant() {
        return UtilisateurCourant.getRole().name();
    }

    /** Factures et Paiements utilisent le même écran (établir, payer, PDF), une instance par page du menu. */
    private JComponent pageFacturesPaiements() {
        FacturePaiementPanel vue = new FacturePaiementPanel();
        new FacturePaiementController(vue, contexte.factureService(), contexte.paiementService(), roleCourant());
        return vue;
    }

    /** Écran Charges ou Dépenses (même contrôleur, une page du menu chacun). */
    private JComponent pageCharges(String page, ChargesDepensesPanel.Mode mode) {
        ChargesDepensesPanel vue = new ChargesDepensesPanel(mode);
        ChargesDepensesController controleur = new ChargesDepensesController(vue,
                contexte.chargeService(), contexte.depenseService(), roleCourant());
        chargeurs.put(page, controleur::charger);
        return vue;
    }

    private Image imageLogo() {
        LogoDentaGest logo = LogoDentaGest.icone(64);
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        logo.paintIcon(null, image.getGraphics(), 0, 0);
        return image;
    }
}
package com.dentagest.ui.layout;

import com.dentagest.config.ApplicationContext;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.ui.controller.CaisseController;
import com.dentagest.ui.controller.ChargesDepensesController;
import com.dentagest.ui.controller.FacturePaiementController;
import com.dentagest.ui.controller.SituationFinanciereController;
import com.dentagest.ui.view.AgendaPanel;
import com.dentagest.ui.view.CaissePanel;
import com.dentagest.ui.view.CalendrierPanel;
import com.dentagest.ui.view.ChargesDepensesPanel;
import com.dentagest.ui.view.FacturePaiementPanel;
import com.dentagest.ui.view.SituationFinancierePanel;
import java.util.HashMap;
import java.util.Map;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.ui.acte.ActesView;
import com.dentagest.ui.antecedent.AntecedentsView;
import com.dentagest.ui.cabinet.CabinetView;
import com.dentagest.ui.medicament.MedicamentsView;
import com.dentagest.ui.patient.PatientsView;
import com.dentagest.ui.session.ChangerMotDePasseDialog;
import com.dentagest.ui.session.ProfilDialog;
import com.dentagest.ui.utilisateur.UtilisateursView;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Fenêtre principale : menu latéral (filtré par rôle) + en-tête + page affichée.
 * Le menu est construit à partir de la matrice des droits : une entrée n'apparaît
 * que si le rôle courant y a accès (BF-04). Le contrôle réel reste fait par les services.
 */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Toutes les pages de l'application, avec le droit nécessaire et le responsable. */
    private static final List<EntreeMenu> TOUTES_LES_PAGES = List.of(
            new EntreeMenu("UTILISATEURS", "Utilisateurs", Droit.COMPTES, true, "Sara Moudnib"),
            new EntreeMenu("CABINET", "Cabinets", Droit.CABINET, true, "Sara Moudnib"),
            // Patients et dossiers médicaux : une seule entrée ; les consultations sont un volet du dossier.
            new EntreeMenu("PATIENTS", "Patients / Dossiers", Droit.PATIENTS, false, "Sara Moudnib"),
            new EntreeMenu("ANTECEDENTS", "Antécédents", Droit.ANTECEDENTS, true, "Sara Moudnib"),
            new EntreeMenu("RENDEZ_VOUS", "Rendez-vous", Droit.RENDEZ_VOUS, true, "Mohamed Abbad"),
            new EntreeMenu("AGENDA", "Agenda", Droit.AGENDA, false, "Mohamed Abbad"),
            new EntreeMenu("ACTES", "Actes", Droit.CATALOGUE_ACTES, false, "Asmaa Oualidi"),
            new EntreeMenu("MEDICAMENTS", "Médicaments", Droit.CATALOGUE_MEDICAMENTS, false, "Asmaa Oualidi"),
            new EntreeMenu("FACTURES", "Factures", Droit.FACTURES, true, "Maryam Khalfaoui"),
            new EntreeMenu("PAIEMENTS", "Paiements", Droit.PAIEMENTS, true, "Maryam Khalfaoui"),
            new EntreeMenu("SITUATION", "Situation financière", Droit.SITUATION_FINANCIERE, false, "Maryam Khalfaoui"),
            new EntreeMenu("CHARGES", "Charges", Droit.CHARGES_DEPENSES, true, "Maryam Khalfaoui"),
            new EntreeMenu("DEPENSES", "Dépenses", Droit.CHARGES_DEPENSES, true, "Maryam Khalfaoui"),
            new EntreeMenu("CAISSE", "Caisse", Droit.CAISSE, false, "Maryam Khalfaoui"));

    private final ApplicationContext contexte;
    private final CardLayout pages = new CardLayout();
    private final JPanel zonePages = new JPanel(pages);
    private final MenuLateral menu;
    private EnTete enTete;
    /** Actions de rafraîchissement des pages, lancées à chaque affichage. */
    private final Map<String, Runnable> chargeurs = new HashMap<>();

    public FenetrePrincipale(ApplicationContext contexte, Runnable seDeconnecter) {
        super("DentaGest — Gestion du cabinet dentaire");
        this.contexte = contexte;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setIconImage(imageLogo());

        List<EntreeMenu> autorisees = pagesAutorisees(contexte.getControleAcces());
        menu = new MenuLateral(autorisees, this::afficher);
        zonePages.setBackground(Theme.FOND);
        for (EntreeMenu entree : autorisees) {
            zonePages.add(creerPage(entree), entree.page());
        }

        JPanel droite = new JPanel(new BorderLayout());
        EnTete enTete = new EnTete(
                () -> ouvrirProfil(),
                () -> new ChangerMotDePasseDialog(this, contexte.getAuthController()).setVisible(true),
                () -> {
                    dispose();
                    seDeconnecter.run();
                });
        this.enTete = enTete;
        droite.add(enTete, BorderLayout.NORTH);
        droite.add(zonePages, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(menu, BorderLayout.WEST);
        getContentPane().add(droite, BorderLayout.CENTER);

        if (!autorisees.isEmpty()) {
            afficher(autorisees.get(0).page());
        }
        setLocationRelativeTo(null);
    }

    /** « Mon profil » : après enregistrement, l'en-tête affiche le nouveau nom. */
    private void ouvrirProfil() {
        ProfilDialog dialogue = new ProfilDialog(this, contexte.getAuthController());
        dialogue.setVisible(true);
        if (dialogue.estModifie()) {
            enTete.actualiser();
        }
    }

    private void afficher(String page) {
        pages.show(zonePages, page);
        menu.activer(page);
        Runnable charger = chargeurs.get(page);
        if (charger != null) {
            charger.run();
        }
    }

    /** Garde seulement les pages que le rôle courant peut ouvrir. */
    private List<EntreeMenu> pagesAutorisees(ControleAcces controle) {
        List<EntreeMenu> resultat = new ArrayList<>();
        for (EntreeMenu entree : TOUTES_LES_PAGES) {
            boolean autorisee = entree.gestionExigee()
                    ? controle.peutGerer(entree.droit())
                    : controle.peutConsulter(entree.droit());
            if (autorisee) {
                resultat.add(entree);
            }
        }
        return resultat;
    }

    /** Écrans déjà développés ; page provisoire pour ceux qui ne sont pas encore prêts. */
    private JComponent creerPage(EntreeMenu entree) {
        switch (entree.page()) {
            case "UTILISATEURS":
                return new UtilisateursView(contexte.getUtilisateurController());
            case "CABINET":
                return new CabinetView(contexte.getCabinetController());
            case "PATIENTS":
                return new PatientsView(contexte);
            case "ANTECEDENTS":
                return new AntecedentsView(contexte.getAntecedentController());

            case "ACTES":
                return new ActesView(contexte.getActController(), contexte.getControleAcces());
            case "MEDICAMENTS":
                return new MedicamentsView(contexte.getMedicamentController(), contexte.getControleAcces());
            case "RENDEZ_VOUS": {
                // Écran de Mohamed : gestion des rendez-vous.
                AgendaPanel vue = new AgendaPanel();
                chargeurs.put(entree.page(), vue::chargerRendezVous);
                return vue;
            }
            case "AGENDA": {
                // Écran de Mohamed : calendrier des rendez-vous.
                CalendrierPanel vue = new CalendrierPanel();
                chargeurs.put(entree.page(), vue::afficherCalendrier);
                return vue;
            }
            case "FACTURES":
            case "PAIEMENTS":
                return pageFacturesPaiements();
            case "SITUATION": {
                SituationFinancierePanel vue = new SituationFinancierePanel();
                new SituationFinanciereController(vue, contexte.situationService(), roleCourant());
                return vue;
            }
            case "CHARGES":
                return pageCharges(entree.page(), ChargesDepensesPanel.Mode.CHARGES);
            case "DEPENSES":
                return pageCharges(entree.page(), ChargesDepensesPanel.Mode.DEPENSES);
            case "CAISSE": {
                CaissePanel vue = new CaissePanel();
                CaisseController controleur = new CaisseController(vue, contexte.caisseService(), roleCourant());
                chargeurs.put(entree.page(), controleur::charger);
                return vue;
            }
            default:
                return new PageEnConstruction(entree);
        }
    }

    /** Rôle de la session en cours, au format attendu par les services du module 4. */
    private String roleCourant() {
        return UtilisateurCourant.getRole().name();
    }

    /** Factures et Paiements utilisent le même écran (établir, payer, PDF), une instance par page du menu. */
    private JComponent pageFacturesPaiements() {
        FacturePaiementPanel vue = new FacturePaiementPanel();
        new FacturePaiementController(vue, contexte.factureService(), contexte.paiementService(), roleCourant());
        return vue;
    }

    /** Écran Charges ou Dépenses (même contrôleur, une page du menu chacun). */
    private JComponent pageCharges(String page, ChargesDepensesPanel.Mode mode) {
        ChargesDepensesPanel vue = new ChargesDepensesPanel(mode);
        ChargesDepensesController controleur = new ChargesDepensesController(vue,
                contexte.chargeService(), contexte.depenseService(), roleCourant());
        chargeurs.put(page, controleur::charger);
        return vue;
    }

    private Image imageLogo() {
        LogoDentaGest logo = LogoDentaGest.icone(64);
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        logo.paintIcon(null, image.getGraphics(), 0, 0);
        return image;
    }
}
