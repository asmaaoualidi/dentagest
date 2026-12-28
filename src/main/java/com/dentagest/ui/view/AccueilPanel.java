package com.dentagest.ui.view;

import com.dentagest.dto.AccueilDto;
import com.dentagest.dto.RendezVousJourDto;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.PastilleStatut;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Page « Accueil » de la secrétaire : chiffres du jour, rendez-vous du jour et accès rapides. Vue seulement. */
public class AccueilPanel extends JPanel {

    private static final DateTimeFormatter DATE_LONGUE =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    private final JLabel lblRendezVous = valeur();
    private final JLabel lblPatients = valeur();
    private final JLabel lblSolde = valeur();
    private final JLabel lblEncaisse = valeur();
    private final JLabel lblReste = valeur();
    private final HistogrammePanel graphEncaissements =
            new HistogrammePanel("Encaissements (7 derniers jours, MAD)", Theme.VERT);
    private final AnneauPanel graphFactures =
            new AnneauPanel("Factures par statut", "Aucune facture", "factures");
    private final HistogrammePanel graphRendezVous =
            new HistogrammePanel("Rendez-vous (7 prochains jours)", Theme.BLEU);
    private final JLabel lblTitreRendezVous = new JLabel("Rendez-vous d'aujourd'hui");
    private final JLabel lblInfo = new JLabel(" ");
    private final JLabel lblMessage = new JLabel(" ");
    private final JLabel lblDate = new JLabel(" ");
    private final BoutonArrondi btnPatients = new BoutonArrondi("Patients", BoutonArrondi.Style.PRINCIPAL);
    private final BoutonArrondi btnRendezVous = new BoutonArrondi("Rendez-vous", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi btnFinances = new BoutonArrondi("Finances", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi btnActualiser = new BoutonArrondi("Actualiser", BoutonArrondi.Style.SECONDAIRE);
    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"Heure", "Patient", "Médecin", "Motif", "Statut"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public AccueilPanel() {
        setLayout(new BorderLayout(10, 12));
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        setBackground(Theme.FOND);

        lblDate.setForeground(Theme.GRIS);
        JPanel entete = new JPanel(new BorderLayout(0, 2));
        entete.setOpaque(false);
        entete.add(Theme.titre("Accueil"), BorderLayout.NORTH);
        entete.add(lblDate, BorderLayout.CENTER);

        JPanel cartes = new JPanel(new GridLayout(1, 5, 12, 0));
        cartes.setOpaque(false);
        cartes.add(carte("Rendez-vous du jour", lblRendezVous));
        cartes.add(carte("Patients", lblPatients));
        cartes.add(carte("Solde de la caisse", lblSolde));
        cartes.add(carte("Encaissé aujourd'hui", lblEncaisse));
        cartes.add(carte("Reste à encaisser", lblReste));

        JPanel graphiques = new JPanel(new GridLayout(1, 3, 12, 0));
        graphiques.setOpaque(false);
        graphiques.add(graphEncaissements);
        graphiques.add(graphFactures);
        graphiques.add(graphRendezVous);

        JPanel blocs = new JPanel(new BorderLayout(0, 12));
        blocs.setOpaque(false);
        blocs.add(cartes, BorderLayout.NORTH);
        blocs.add(graphiques, BorderLayout.CENTER);

        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);
        haut.add(entete, BorderLayout.NORTH);
        haut.add(blocs, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        lblTitreRendezVous.setFont(Theme.police(Font.BOLD, 15));
        JTable tableau = new JTable(modele);
        Theme.styliserTableau(tableau);
        // Colonne « Statut » : pastille de couleur avec le texte en français.
        tableau.getColumnModel().getColumn(4).setCellRenderer(new PastilleStatut(new PastilleStatut.Choix() {
            @Override
            public Color couleur(Object valeur) {
                return switch (String.valueOf(valeur)) {
                    case "PLANIFIE" -> Theme.BLEU;
                    case "TERMINE" -> Theme.VERT;
                    case "ANNULE" -> Theme.ROUGE;
                    default -> Theme.GRIS;
                };
            }

            @Override
            public String texte(Object valeur) {
                return switch (String.valueOf(valeur)) {
                    case "PLANIFIE" -> "Planifié";
                    case "TERMINE" -> "Terminé";
                    case "ANNULE" -> "Annulé";
                    default -> String.valueOf(valeur);
                };
            }
        }));
        JPanel centre = Theme.carte();
        centre.setLayout(new BorderLayout(0, 8));
        centre.add(lblTitreRendezVous, BorderLayout.NORTH);
        centre.add(Theme.defilement(tableau), BorderLayout.CENTER);
        centre.add(lblInfo, BorderLayout.SOUTH);
        add(centre, BorderLayout.CENTER);

        JPanel acces = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acces.setOpaque(false);
        acces.add(btnPatients);
        acces.add(btnRendezVous);
        acces.add(btnFinances);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(btnActualiser);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.setOpaque(false);
        bas.add(acces, BorderLayout.WEST);
        bas.add(lblMessage, BorderLayout.CENTER);
        bas.add(actions, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    public void setOnPatients(Runnable action) {
        btnPatients.addActionListener(e -> action.run());
    }

    public void setOnRendezVous(Runnable action) {
        btnRendezVous.addActionListener(e -> action.run());
    }

    public void setOnFinances(Runnable action) {
        btnFinances.addActionListener(e -> action.run());
    }

    public void setOnActualiser(Runnable action) {
        btnActualiser.addActionListener(e -> action.run());
    }

    public void setChargement(boolean enCours) {
        btnActualiser.setEnabled(!enCours);
        if (enCours) {
            message("Chargement…", true);
        }
    }

    public void afficher(AccueilDto d) {
        lblDate.setText("Journée du " + LocalDate.now().format(DATE_LONGUE));
        lblRendezVous.setText(String.valueOf(d.rendezVous().size()));
        lblPatients.setText(String.valueOf(d.nombrePatients()));
        lblSolde.setText(d.soldeCaisse() + " MAD");
        lblSolde.setForeground(d.soldeCaisse().signum() < 0 ? Theme.ROUGE : Theme.VERT);
        lblEncaisse.setText(d.encaisseAujourdhui() + " MAD");
        lblReste.setText(d.resteAEncaisser() + " MAD");
        lblReste.setForeground(d.resteAEncaisser().signum() > 0 ? Theme.ROUGE : Theme.VERT);

        graphEncaissements.setDonnees(d.encaissementsSemaine());
        graphFactures.setDonnees(d.facturesParStatut());
        graphRendezVous.setDonnees(d.rendezVousSemaine());

        modele.setRowCount(0);
        for (RendezVousJourDto r : d.rendezVous()) {
            modele.addRow(new Object[]{r.heure(), r.patient(), r.medecin(), r.motif(), r.statut()});
        }
        lblTitreRendezVous.setText(d.rendezVous().isEmpty()
                ? "Aucun rendez-vous aujourd'hui"
                : "Rendez-vous d'aujourd'hui (" + d.rendezVous().size() + ")");

        String dernier = d.dernierPatient() == null || d.dernierPatient().isBlank() ? "aucun" : d.dernierPatient();
        lblInfo.setText("Dernier patient ajouté : " + dernier + "   |   Factures non soldées : "
                + d.facturesNonSoldees());
        lblInfo.setForeground(Theme.GRIS);
        message(" ", true);
    }

    public void afficherErreur(String texte) {
        message(texte, false);
    }

    private void message(String texte, boolean neutre) {
        lblMessage.setText(texte);
        lblMessage.setForeground(neutre ? Theme.GRIS : Theme.ROUGE);
    }

    /** Carte blanche : petit titre gris et grande valeur. */
    private static JPanel carte(String titre, JLabel valeur) {
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 6));
        JLabel libelle = Theme.sousTitre(titre);
        libelle.setHorizontalAlignment(SwingConstants.CENTER);
        carte.add(libelle, BorderLayout.NORTH);
        carte.add(valeur, BorderLayout.CENTER);
        return carte;
    }

    private static JLabel valeur() {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(Theme.police(Font.BOLD, 22));
        l.setForeground(Theme.BLEU);
        return l;
    }
}