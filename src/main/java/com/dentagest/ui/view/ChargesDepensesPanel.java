package com.dentagest.ui.view;

import com.dentagest.domain.Charge;
import com.dentagest.domain.Depense;
import com.dentagest.domain.ModePaiement;
import com.dentagest.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Vue Charges et dépenses : aucun accès à la base, aucune règle métier. */
public class ChargesDepensesPanel extends JPanel {

    /** Ce que l'écran affiche : les deux onglets, seulement les charges ou seulement les dépenses. */
    public enum Mode { LES_DEUX, CHARGES, DEPENSES }

    private final Mode mode;
    private final JTabbedPane onglets = new JTabbedPane();

    // Onglet Charges
    private final JTextField txtNom = new JTextField(18);
    private final JTextField txtType = new JTextField(18);
    private final JTextField txtMontantPrevu = new JTextField(10);
    private final JComboBox<String> cbPeriodicite =
            new JComboBox<>(new String[]{"MENSUELLE", "TRIMESTRIELLE", "ANNUELLE", "PONCTUELLE"});
    private final JButton btnCreerCharge = Theme.bouton("Créer la charge", true);
    private final DefaultTableModel modeleCharges = modele("Nom", "Type", "Montant prévu (MAD)", "Périodicité");

    // Onglet Dépenses
    private final JComboBox<Charge> cbCharge = new JComboBox<>();
    private final JTextField txtDate = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField txtMontant = new JTextField(10);
    private final JTextField txtDescription = new JTextField(22);
    private final JComboBox<ModePaiement> cbMode = new JComboBox<>(ModePaiement.values());
    private final JButton btnEnregistrerDepense = Theme.bouton("Enregistrer la dépense", true);
    private final DefaultTableModel modeleDepenses =
            modele("Date", "N° charge", "Montant (MAD)", "Description", "Mode de paiement");

    private final JLabel lblMessage = new JLabel(" ");
    private final JProgressBar progression = new JProgressBar();

    /** Écran complet avec les deux onglets. */
    public ChargesDepensesPanel() {
        this(Mode.LES_DEUX);
    }

    /** Écran réservé aux charges ou aux dépenses : une page du menu, sans onglets. */
    public ChargesDepensesPanel(Mode mode) {
        this.mode = mode;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        String titre = switch (mode) {
            case CHARGES -> "Charges du cabinet";
            case DEPENSES -> "Dépenses du cabinet";
            default -> "Charges et dépenses du cabinet";
        };
        add(Theme.titre(titre), BorderLayout.NORTH);

        cbCharge.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Charge c) {
                    setText(c.getNom() + " (prévu : " + c.getMontantPrevu() + " MAD)");
                }
                return this;
            }
        });

        if (mode == Mode.CHARGES) {
            add(ongletCharges(), BorderLayout.CENTER);
        } else if (mode == Mode.DEPENSES) {
            add(ongletDepenses(), BorderLayout.CENTER);
        } else {
            onglets.addTab("Charges", ongletCharges());
            onglets.addTab("Dépenses", ongletDepenses());
            add(onglets, BorderLayout.CENTER);
        }

        progression.setIndeterminate(true);
        progression.setVisible(false);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.setOpaque(false);
        bas.add(lblMessage, BorderLayout.CENTER);
        bas.add(progression, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    private JPanel ongletCharges() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        ligne(form, 0, "Nom *", txtNom);
        ligne(form, 1, "Type *", txtType);
        ligne(form, 2, "Montant prévu (MAD) *", txtMontantPrevu);
        ligne(form, 3, "Périodicité *", cbPeriodicite);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        boutons.setOpaque(false);
        boutons.add(btnCreerCharge);
        ligne(form, 4, "", boutons);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tableau(modeleCharges)), BorderLayout.CENTER);
        return p;
    }

    private JPanel ongletDepenses() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        ligne(form, 0, "Charge *", cbCharge);
        ligne(form, 1, "Date (aaaa-mm-jj) *", txtDate);
        ligne(form, 2, "Montant réel (MAD) *", txtMontant);
        ligne(form, 3, "Description", txtDescription);
        ligne(form, 4, "Mode de paiement *", cbMode);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        boutons.setOpaque(false);
        boutons.add(btnEnregistrerDepense);
        ligne(form, 5, "", boutons);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tableau(modeleDepenses)), BorderLayout.CENTER);
        return p;
    }

    // ---- Abonnements des boutons (appelés par le contrôleur)
    /** Affiche l'onglet demandé (0 = Charges, 1 = Dépenses) quand l'écran a les deux onglets. */
    public void afficherOnglet(int index) {
        if (mode == Mode.LES_DEUX && index >= 0 && index < onglets.getTabCount()) {
            onglets.setSelectedIndex(index);
        }
    }

    public void setOnCreerCharge(Runnable action) {
        btnCreerCharge.addActionListener(e -> action.run());
    }

    public void setOnEnregistrerDepense(Runnable action) {
        btnEnregistrerDepense.addActionListener(e -> action.run());
    }

    // ---- Lecture des champs (texte brut : la validation est faite par le contrôleur)
    public String getNom() { return txtNom.getText().trim(); }
    public String getType() { return txtType.getText().trim(); }
    public String getMontantPrevuTexte() { return txtMontantPrevu.getText().trim(); }
    public String getPeriodicite() { return (String) cbPeriodicite.getSelectedItem(); }
    public Charge getChargeSelectionnee() { return (Charge) cbCharge.getSelectedItem(); }
    public String getDateTexte() { return txtDate.getText().trim(); }
    public String getMontantTexte() { return txtMontant.getText().trim(); }
    public String getDescription() { return txtDescription.getText().trim(); }
    public ModePaiement getMode() { return (ModePaiement) cbMode.getSelectedItem(); }

    // ---- Affichage
    public void afficher(List<Charge> charges, List<Depense> depenses) {
        modeleCharges.setRowCount(0);
        cbCharge.removeAllItems();
        for (Charge c : charges) {
            modeleCharges.addRow(new Object[]{c.getNom(), c.getType(), c.getMontantPrevu(), c.getPeriodicite()});
            cbCharge.addItem(c);
        }
        modeleDepenses.setRowCount(0);
        for (Depense d : depenses) {
            modeleDepenses.addRow(new Object[]{d.getDateDepense(), d.getIdCharge(), d.getMontant(),
                    d.getDescription(), d.getModePaiement()});
        }
    }

    public void viderFormCharge() {
        txtNom.setText("");
        txtType.setText("");
        txtMontantPrevu.setText("");
    }

    public void viderFormDepense() {
        txtDate.setText(LocalDate.now().toString());
        txtMontant.setText("");
        txtDescription.setText("");
    }

    public void message(String texte, boolean succes) {
        lblMessage.setText(texte);
        lblMessage.setForeground(succes ? Theme.VERT : Theme.ROUGE);
    }

    public void setChargement(boolean enCours) {
        btnCreerCharge.setEnabled(!enCours);
        btnEnregistrerDepense.setEnabled(!enCours);
        progression.setVisible(enCours);
    }

    // ---- Outils de mise en page
    private static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTable tableau(DefaultTableModel m) {
        return Theme.tableau(m);
    }

    private static void ligne(JPanel p, int row, String libelle, JComponent champ) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 10);
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        JLabel l = new JLabel(libelle);
        l.setForeground(Theme.TEXTE);
        p.add(l, g);
        g.gridx = 1;
        p.add(champ, g);
    }
}