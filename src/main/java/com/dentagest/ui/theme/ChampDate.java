package com.dentagest.ui.theme;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Champ de date avec un petit calendrier : on peut taper la date (jj/mm/aaaa)
 * ou cliquer sur l'icône de calendrier, à droite dans le champ, et choisir le mois, l'année puis le jour.
 * Le texte reste la valeur du champ : le contrôleur le lit comme avant.
 *
 * Le calendrier s'ouvre dans une petite fenêtre sans bordure (JDialog) et non dans un JPopupMenu :
 * dans un JPopupMenu, la liste déroulante des années ne peut pas s'ouvrir.
 * La fenêtre se ferme quand on choisit un jour, quand on appuie sur Échap ou quand on clique ailleurs.
 */
public class ChampDate extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] MOIS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet",
        "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
    private static final String[] JOURS = {"Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di"};
    private static final int PREMIERE_ANNEE = 1900;

    private final JTextField texte = Theme.champ();
    /** Icône dans le champ, à droite : un clic ouvre le calendrier. */
    private final JButton bouton = new JButton(new IconeCalendrier(Theme.BLEU));
    private final JPanel contenu = new JPanel(new BorderLayout(0, 8));
    private JDialog fenetre;
    private final JComboBox<String> choixMois = new JComboBox<>(MOIS);
    private final JComboBox<Integer> choixAnnee = new JComboBox<>();
    private final JPanel grille = new JPanel(new GridLayout(0, 7, 2, 2));
    /** Vrai : les jours après aujourd'hui sont grisés (une date de naissance n'est pas dans le futur). */
    private final boolean jusquAujourdhui;
    private boolean miseAJour; // évite de redessiner pendant qu'on change les deux listes

    public ChampDate(boolean jusquAujourdhui) {
        super(new BorderLayout());
        this.jusquAujourdhui = jusquAujourdhui;
        setOpaque(false);
        // L'icône est posée DANS le champ de saisie, à droite (comme dans un navigateur).
        bouton.setRolloverIcon(new IconeCalendrier(Theme.BLEU_FONCE));
        bouton.setToolTipText("Ouvrir le calendrier");
        bouton.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
        bouton.setContentAreaFilled(false);
        bouton.setFocusPainted(false);
        bouton.setFocusable(false);
        bouton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        texte.setLayout(new BorderLayout());
        texte.add(bouton, BorderLayout.EAST);
        add(texte, BorderLayout.CENTER);

        int derniereAnnee = LocalDate.now().getYear() + (jusquAujourdhui ? 0 : 5);
        for (int annee = derniereAnnee; annee >= PREMIERE_ANNEE; annee--) {
            choixAnnee.addItem(annee);
        }
        Theme.styliserListe(choixMois);
        Theme.styliserListe(choixAnnee);
        choixAnnee.setMaximumRowCount(15); // plus d'années visibles d'un coup
        choixMois.addActionListener(e -> dessinerMois());
        choixAnnee.addActionListener(e -> dessinerMois());

        JButton precedent = petitBouton("<");
        precedent.addActionListener(e -> changerMois(-1));
        JButton suivant = petitBouton(">");
        suivant.addActionListener(e -> changerMois(1));
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        haut.setOpaque(false);
        haut.add(precedent);
        haut.add(choixMois);
        haut.add(choixAnnee);
        haut.add(suivant);

        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDURE),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        contenu.add(haut, BorderLayout.NORTH);
        grille.setOpaque(false);
        contenu.add(grille, BorderLayout.CENTER);

        bouton.addActionListener(e -> ouvrir());
    }

    public String getText() {
        return texte.getText();
    }

    public void setText(String valeur) {
        texte.setText(valeur);
    }

    /** Le champ de saisie, pour que le formulaire puisse colorer sa bordure en cas d'erreur. */
    public JTextField champTexte() {
        return texte;
    }

    /** Fiche en lecture seule : on ne tape plus et l'icône disparaît. */
    public void verrouiller() {
        texte.setEditable(false);
        texte.setBackground(Theme.FOND);
        bouton.setVisible(false);
    }

    // ------------------------------------------------------------------ calendrier

    private void ouvrir() {
        LocalDate depart = dateTapee();
        if (depart == null) {
            depart = LocalDate.now();
        }
        miseAJour = true;
        choixMois.setSelectedIndex(depart.getMonthValue() - 1);
        choixAnnee.setSelectedItem(depart.getYear());
        miseAJour = false;
        if (fenetre == null) {
            creerFenetre();
        }
        dessinerMois();
        fenetre.pack();
        // sous le champ, aligné sur son bord droit, pour rester dans la fenêtre du formulaire
        Point coin = texte.getLocationOnScreen();
        fenetre.setLocation(coin.x + texte.getWidth() - fenetre.getWidth(), coin.y + texte.getHeight() + 2);
        fenetre.setVisible(true);
    }

    /** Petite fenêtre sans bordure qui contient le calendrier ; créée au premier clic. */
    private void creerFenetre() {
        fenetre = new JDialog(SwingUtilities.getWindowAncestor(this));
        fenetre.setUndecorated(true);
        fenetre.setContentPane(contenu);
        // Clic en dehors du calendrier : la fenêtre perd le focus et se ferme.
        fenetre.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                fenetre.setVisible(false);
            }
        });
        // Échap ferme le calendrier sans rien choisir.
        contenu.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fermer");
        contenu.getActionMap().put("fermer", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                fenetre.setVisible(false);
            }
        });
    }

    /** La date déjà écrite dans le champ, ou null si elle est vide ou mal écrite. */
    private LocalDate dateTapee() {
        try {
            return LocalDate.parse(texte.getText().trim(), FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void changerMois(int decalage) {
        YearMonth mois = moisAffiche().plusMonths(decalage);
        if (mois.getYear() < PREMIERE_ANNEE || mois.getYear() > choixAnnee.getItemAt(0)) {
            return; // hors de la liste des années
        }
        miseAJour = true;
        choixMois.setSelectedIndex(mois.getMonthValue() - 1);
        choixAnnee.setSelectedItem(mois.getYear());
        miseAJour = false;
        dessinerMois();
    }

    private YearMonth moisAffiche() {
        return YearMonth.of((Integer) choixAnnee.getSelectedItem(), choixMois.getSelectedIndex() + 1);
    }

    /** Remplit la grille : les noms des jours, des cases vides avant le 1er, puis un bouton par jour. */
    private void dessinerMois() {
        if (miseAJour || choixAnnee.getSelectedItem() == null) {
            return;
        }
        grille.removeAll();
        for (String jour : JOURS) {
            JLabel nom = new JLabel(jour, SwingConstants.CENTER);
            nom.setFont(Theme.police(java.awt.Font.BOLD, 12));
            nom.setForeground(Theme.TEXTE_SECONDAIRE);
            grille.add(nom);
        }
        YearMonth mois = moisAffiche();
        // Lundi = 1 … dimanche = 7 : nombre de cases vides avant le 1er du mois
        int casesVides = mois.atDay(1).getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        for (int i = 0; i < casesVides; i++) {
            grille.add(new JLabel(""));
        }
        LocalDate aujourdhui = LocalDate.now();
        LocalDate choisie = dateTapee();
        for (int jour = 1; jour <= mois.lengthOfMonth(); jour++) {
            LocalDate date = mois.atDay(jour);
            JButton caseJour = petitBouton(String.valueOf(jour));
            if (date.equals(choisie)) {
                caseJour.setBackground(Theme.BLEU);
                caseJour.setForeground(Theme.CARTE);
            } else if (date.equals(aujourdhui)) {
                caseJour.setForeground(Theme.BLEU);
            }
            if (jusquAujourdhui && date.isAfter(aujourdhui)) {
                caseJour.setEnabled(false);
            }
            caseJour.addActionListener(e -> choisir(date));
            grille.add(caseJour);
        }
        grille.revalidate();
        grille.repaint();
        if (fenetre != null) {
            fenetre.pack();
        }
    }

    private void choisir(LocalDate date) {
        texte.setText(date.format(FORMAT));
        fenetre.setVisible(false);
        texte.requestFocusInWindow();
    }

    private static JButton petitBouton(String libelle) {
        JButton b = new JButton(libelle);
        b.setFont(Theme.police(java.awt.Font.PLAIN, 12));
        b.setFocusPainted(false);
        b.setMargin(new java.awt.Insets(2, 2, 2, 2));
        b.setPreferredSize(new Dimension(38, 28));
        b.setBackground(Theme.CARTE);
        b.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        return b;
    }
}
