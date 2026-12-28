package com.dentagest.ui.view;

import com.dentagest.dto.AccueilDto;
import com.dentagest.dto.RendezVousJourDto;
import com.dentagest.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Page « Home » de la secrétaire : chiffres du jour, rendez-vous du jour et accès rapides. Vue seulement. */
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
    private final JButton btnPatients = Theme.bouton("Patients", true);
    private final JButton btnRendezVous = Theme.bouton("Rendez-vous", true);
    private final JButton btnFinances = Theme.bouton("Finances", true);
    private final JButton btnActualiser = Theme.bouton("Actualiser", false);
    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"Heure", "Patient", "Médecin", "Motif", "Statut"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public AccueilPanel() {
        setLayout(new BorderLayout(10, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        lblDate.setForeground(Theme.GRIS);
        JPanel entete = new JPanel(new BorderLayout(0, 2));
        entete.setOpaque(false);
        entete.add(Theme.titre("Home"), BorderLayout.NORTH);
        entete.add(lblDate, BorderLayout.CENTER);

        JPanel cartes = new JPanel(new GridLayout(1, 5, 12, 0));
        cartes.setOpaque(false);
        cartes.add(Theme.carte("Rendez-vous du jour", lblRendezVous));
        cartes.add(Theme.carte("Patients", lblPatients));
        cartes.add(Theme.carte("Solde de la caisse", lblSolde));
        cartes.add(Theme.carte("Encaissé aujourd'hui", lblEncaisse));
        cartes.add(Theme.carte("Reste à encaisser", lblReste));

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

        lblTitreRendezVous.setFont(lblTitreRendezVous.getFont().deriveFont(Font.BOLD, 15f));
        JScrollPane liste = new JScrollPane(Theme.tableau(modele));
        liste.setBorder(BorderFactory.createLineBorder(new Color(0xD0D7DE)));
        JPanel centre = new JPanel(new BorderLayout(0, 6));
        centre.setOpaque(false);
        centre.add(lblTitreRendezVous, BorderLayout.NORTH);
        centre.add(liste, BorderLayout.CENTER);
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

    private static JLabel valeur() {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
        return l;
    }
}
