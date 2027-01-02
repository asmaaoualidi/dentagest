package com.dentagest.ui.layout;

import com.dentagest.config.ApplicationContext;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.repository.jdbcMySql.AccueilRepoImpl;
import com.dentagest.service.impl.AccueilServiceImpl;
import com.dentagest.ui.controller.AccueilController;
import com.dentagest.ui.controller.CaisseController;
import com.dentagest.ui.controller.ChargesDepensesController;
import com.dentagest.ui.view.AccueilPanel;
import com.dentagest.ui.view.AgendaPanel;
import com.dentagest.ui.view.CaissePanel;
import com.dentagest.ui.view.ChargesDepensesPanel;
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
import com.dentagest.ui.session.SurveillanceInactivite;
import com.dentagest.ui.tableaudebord.TableauDeBordAdminView;
import com.dentagest.ui.utilisateur.UtilisateursView;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Fenêtre principale : menu latéral (filtré par rôle) + en-tête + page affichée.
 * Le menu est construit à partir de la matrice des droits : une entrée n'apparaît
 * que si le rôle courant y a accès (BF-04). Le contrôle réel reste fait par les services.
 */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Toutes les pages de l'application, avec le droit nécessaire et le responsable. */
    private static final List<EntreeMenu> TOUTES_LES_PAGES = List.of(
            // Page Home de la secrétaire : première entrée, ouverte à la connexion.
            new EntreeMenu("HOME", "Accueil", Droit.ACCUEIL, false, "Maryam Khalfaoui"),
            // Page « Home » de l'administrateur : vue d'ensemble des comptes et des cabinets (demande du professeur).
            new EntreeMenu("HOME_ADMIN", "Accueil", Droit.COMPTES, true, "Sara Moudnib"),
            new EntreeMenu("UTILISATEURS", "Utilisateurs", Droit.COMPTES, true, "Sara Moudnib"),
            new EntreeMenu("CABINET", "Cabinets", Droit.CABINET, true, "Sara Moudnib"),
            // Patients et dossiers médicaux : une seule entrée ; les consultations sont un volet du dossier.
            new EntreeMenu("PATIENTS", "Patients / Dossiers", Droit.PATIENTS, false, "Sara Moudnib"),
            new EntreeMenu("ANTECEDENTS", "Antécédents", Droit.ANTECEDENTS, true, "Sara Moudnib"),
            new EntreeMenu("RENDEZ_VOUS", "Agenda et rendez-vous",
                    Droit.RENDEZ_VOUS, true, "Mohamed Abbad"),
            new EntreeMenu("DEVIS", "Devis", Droit.CATALOGUE_ACTES, false, "Asmaa Oualidi"),
            new EntreeMenu("ACTES", "Actes", Droit.CATALOGUE_ACTES, false, "Asmaa Oualidi"),
            new EntreeMenu("MEDICAMENTS", "Médicaments", Droit.CATALOGUE_MEDICAMENTS, false, "Asmaa Oualidi"),
            // Une seule entrée « Finances » (onglets Caisse, Charges, Dépenses).
            // Factures, paiements et situation financière d'un patient : dans son dossier médical (volet « Factures »).
            new EntreeMenu("FINANCES", "Finances", Droit.CAISSE, false, "Maryam Khalfaoui"),
            new EntreeMenu("PARAMETRES", "Paramètres", Droit.AUTHENTIFICATION, false, "DentaGest"));

    private final ApplicationContext contexte;
    private final CardLayout pages = new CardLayout();
    private final JPanel zonePages = new JPanel(pages);
    private final MenuLateral menu;
    private EnTete enTete;
    private Runnable deconnexion;
    /** Actions de rafraîchissement des pages, lancées à chaque affichage. */
    private final Map<String, Runnable> chargeurs = new HashMap<>();
    /** BNF-01 : ferme la session après une période sans activité. */
    private final SurveillanceInactivite inactivite;

    public FenetrePrincipale(ApplicationContext contexte, Runnable seDeconnecter) {
        super("DentaGest — Gestion du cabinet dentaire");
        this.contexte = contexte;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setIconImage(imageLogo());
        inactivite = new SurveillanceInactivite(() -> fermerSessionInactive(seDeconnecter));
        deconnexion = () -> {
            inactivite.arreter();
            dispose();
            seDeconnecter.run();
        };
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
                    inactivite.arreter();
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

        inactivite.demarrer();
    }

    /**
     * BNF-01 : après la période d'inactivité, les fenêtres ouvertes (dossier, formulaire…) sont fermées,
     * un message l'explique, puis la session est fermée comme avec « Se déconnecter »
     * (le jeton « Se souvenir de moi » de ce poste est supprimé : il faudra retaper le mot de passe).
     */
    private void fermerSessionInactive(Runnable seDeconnecter) {
        for (Window fenetre : getOwnedWindows()) {
            fenetre.dispose();
        }
        Messages.information(this, "Votre session a été fermée après " + inactivite.delaiEnTexte()
                + " sans activité. Reconnectez-vous pour continuer.");
        dispose();
        seDeconnecter.run();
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
            case "HOME":
                return pageHome(entree.page());
            case "HOME_ADMIN": {
                TableauDeBordAdminView vue = new TableauDeBordAdminView(contexte.getTableauDeBordController());
                chargeurs.put(entree.page(), vue::charger); // chiffres relus à chaque ouverture
                return vue;
            }
            case "UTILISATEURS":
                return new UtilisateursView(contexte.getUtilisateurController());
            case "CABINET":
                return new CabinetView(contexte.getCabinetController());
            case "PATIENTS":
                return new PatientsView(contexte);
            case "ANTECEDENTS":
                return new AntecedentsView(contexte.getAntecedentController());
            case "DEVIS": {
                com.dentagest.ui.devis.DevisView vue = new com.dentagest.ui.devis.DevisView(contexte);
                chargeurs.put(entree.page(), vue::charger);
                return vue;
            }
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
            case "PARAMETRES":
                return new com.dentagest.ui.parametres.ParametresView(
                        this::ouvrirProfil,
                        () -> new ChangerMotDePasseDialog(this, contexte.getAuthController()).setVisible(true),
                        deconnexion);
            case "FINANCES":
                return pageFinances(entree.page());
            default:
                return new PageEnConstruction(entree);
        }
    }

    /** Rôle de la session en cours, au format attendu par les services du module 4. */
    private String roleCourant() {
        return UtilisateurCourant.getRole().name();
    }

    /** Page « Home » : chiffres du jour et boutons qui ouvrent les pages Patients, Rendez-vous et Finances. */
    private JComponent pageHome(String page) {
        AccueilPanel vue = new AccueilPanel();
        AccueilController controleur = new AccueilController(vue,
                new AccueilServiceImpl(new AccueilRepoImpl()), roleCourant());
        vue.setOnPatients(() -> afficher("PATIENTS"));
        vue.setOnRendezVous(() -> afficher("RENDEZ_VOUS"));
        vue.setOnFinances(() -> afficher("FINANCES"));
        chargeurs.put(page, controleur::charger);
        return vue;
    }

    /** Page « Finances » : un onglet par écran autorisé pour le rôle courant. */
    private JComponent pageFinances(String page) {
        ControleAcces controle = contexte.getControleAcces();
        JTabbedPane onglets = new JTabbedPane();
        List<Runnable> rechargements = new ArrayList<>();

        if (controle.peutConsulter(Droit.CAISSE)) {
            CaissePanel vue = new CaissePanel();
            CaisseController controleur = new CaisseController(vue, contexte.caisseService(), roleCourant());
            onglets.addTab("Caisse", vue);
            rechargements.add(controleur::charger);
        }
        // Charges et dépenses : réservées à qui peut les gérer (le médecin) ; le service refuse les autres.
        if (controle.peutGerer(Droit.CHARGES_DEPENSES)) {
            onglets.addTab("Charges", pageCharges("FINANCES_CHARGES", ChargesDepensesPanel.Mode.CHARGES));
            rechargements.add(chargeurs.remove("FINANCES_CHARGES"));
            onglets.addTab("Dépenses", pageCharges("FINANCES_DEPENSES", ChargesDepensesPanel.Mode.DEPENSES));
            rechargements.add(chargeurs.remove("FINANCES_DEPENSES"));
        }
        // À chaque ouverture de la page, on recharge les écrans qui ont un chargeur.
        chargeurs.put(page, () -> rechargements.forEach(Runnable::run));
        return onglets;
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