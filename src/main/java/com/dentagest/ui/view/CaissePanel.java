package com.dentagest.ui.view;

import com.dentagest.dto.ResumeCaisseDto;
import com.dentagest.ui.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Vue Caisse : aucun accès à la base, aucune règle métier. */
public class CaissePanel extends JPanel {

    private final JLabel lblSolde = valeur();
    private final JLabel lblEntrees = valeur();
    private final JLabel lblSorties = valeur();
    private final JLabel lblMessage = new JLabel(" ");
    private final JButton btnActualiser = Theme.bouton("Actualiser", true);
    private final JProgressBar progression = new JProgressBar();
    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"Type", "Montant (MAD)", "Libellé"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public CaissePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titre = Theme.titre("Caisse du cabinet");

        JPanel cartes = new JPanel(new GridLayout(1, 3, 12, 0));
        cartes.setOpaque(false);
        cartes.add(Theme.carte("Solde", lblSolde));
        cartes.add(Theme.carte("Entrées (paiements)", lblEntrees));
        cartes.add(Theme.carte("Sorties (dépenses)", lblSorties));

        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        JTable table = Theme.tableau(modele);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new java.awt.Color(0xD0D7DE)));
        add(scroll, BorderLayout.CENTER);

        progression.setIndeterminate(true);
        progression.setVisible(false);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.setOpaque(false);
        bas.add(lblMessage, BorderLayout.CENTER);
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        droite.setOpaque(false);
        droite.add(progression);
        droite.add(btnActualiser);
        bas.add(droite, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    public void setOnActualiser(Runnable action) {
        btnActualiser.addActionListener(e -> action.run());
    }

    /** Désactive le bouton et affiche la barre de progression pendant le chargement. */
    public void setChargement(boolean enCours) {
        btnActualiser.setEnabled(!enCours);
        progression.setVisible(enCours);
        if (enCours) {
            lblMessage.setText("Chargement…");
            lblMessage.setForeground(Theme.GRIS);
        }
    }

    public void afficher(ResumeCaisseDto r) {
        String solde = String.valueOf(r.getCaisse().getSolde());
        lblSolde.setText(solde + " MAD");
        lblSolde.setForeground(solde.startsWith("-") ? Theme.ROUGE : Theme.VERT);
        lblEntrees.setText(r.getEntrees() + " MAD");
        lblSorties.setText(r.getSorties() + " MAD");

        modele.setRowCount(0);
        for (var m : r.getJournal()) {
            modele.addRow(new Object[]{m.getType(), m.getMontant(), m.getLibelle()});
        }

        if (r.isCoherent()) {
            lblMessage.setText("Caisse cohérente : solde = entrées − sorties.");
            lblMessage.setForeground(Theme.VERT);
        } else {
            lblMessage.setText("Incohérence détectée entre le solde et les mouvements.");
            lblMessage.setForeground(Theme.ROUGE);
        }
    }

    public void afficherErreur(String message) {
        lblMessage.setText(message);
        lblMessage.setForeground(Theme.ROUGE);
    }

    private static JLabel valeur() {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 22f));
        return l;
    }
}