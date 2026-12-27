package com.dentagest.ui.theme;

import java.awt.Color;
import java.awt.Component;
import java.awt.AWTEvent;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Charte graphique de DentaGest (chapitre 3 du cahier des charges), partagée par tous les écrans.
 * Menu latéral bleu, fond clair, cartes blanches, tableaux simples, boutons arrondis.
 */
public final class Theme {

    // Couleurs de la charte
    /** Bleu principal #0076A8 : menu latéral, titres, boutons principaux. */
    public static final Color BLEU = new Color(0x0076A8);
    public static final Color BLEU_FONCE = new Color(0x005F87);
    /** Bleu clair #CFE8F7 : élément de menu actif. */
    public static final Color BLEU_CLAIR = new Color(0xCFE8F7);
    /** Fond de la zone de travail #F2F2F2 et cartes #FFFFFF. */
    public static final Color FOND = new Color(0xF2F2F2);
    public static final Color CARTE = Color.WHITE;

    // Couleurs complémentaires
    public static final Color TEXTE = new Color(0x1F2D3D);
    public static final Color TEXTE_SECONDAIRE = new Color(0x6B7785);
    public static final Color BORDURE = new Color(0xDCE1E6);
    public static final Color LIGNE_SURVOL = new Color(0xEEF6FB);

    // Pastilles de statut : vert, jaune, rouge, gris
    public static final Color VERT = new Color(0x2E9E5B);
    public static final Color JAUNE = new Color(0xE0A800);
    public static final Color ROUGE = new Color(0xD64545);
    public static final Color GRIS = new Color(0x8A949E);

    public static final int ARRONDI = 14;

    private static String police = "SansSerif";

    private Theme() {
    }

    /** À appeler une fois au démarrage, avant de créer les fenêtres. */
    public static void installer() {
        police = choisirPolice();
        UIManager.put("Label.font", police(Font.PLAIN, 14));
        UIManager.put("Button.font", police(Font.BOLD, 14));
        UIManager.put("TextField.font", police(Font.PLAIN, 14));
        UIManager.put("PasswordField.font", police(Font.PLAIN, 14));
        UIManager.put("ComboBox.font", police(Font.PLAIN, 14));
        UIManager.put("Table.font", police(Font.PLAIN, 14));
        UIManager.put("TableHeader.font", police(Font.BOLD, 13));
        UIManager.put("OptionPane.messageFont", police(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", police(Font.BOLD, 13));
        UIManager.put("Panel.background", FOND);
        UIManager.put("OptionPane.background", CARTE);
        UIManager.put("Label.foreground", TEXTE);
        installerDeselection();
    }

    /** Un clic sur le fond d'une fenêtre (hors tableau, champ ou bouton) désélectionne tout. */
    private static void installerDeselection() {
        Toolkit.getDefaultToolkit().addAWTEventListener(evenement -> {
            if (evenement.getID() != MouseEvent.MOUSE_PRESSED
                    || !(evenement.getSource() instanceof Window fenetre)) {
                return;
            }
            MouseEvent clic = (MouseEvent) evenement;
            Component cible = SwingUtilities.getDeepestComponentAt(fenetre, clic.getX(), clic.getY());
            if (cible instanceof JPanel || cible instanceof JLabel) {
                toutDeselectionner(fenetre);
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    private static void toutDeselectionner(Container parent) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JTable tableau) {
                tableau.clearSelection();
            } else if (c instanceof JList<?> liste) {
                liste.clearSelection();
            } else if (c instanceof Container conteneur) {
                toutDeselectionner(conteneur);
            }
        }
    }

    public static Font police(int style, int taille) {
        return new Font(police, style, taille);
    }

    // ------------------------------------------------------------------ textes

    public static JLabel titre(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(police(Font.BOLD, 24));
        label.setForeground(BLEU);
        return label;
    }

    public static JLabel sousTitre(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(police(Font.PLAIN, 13));
        label.setForeground(TEXTE_SECONDAIRE);
        return label;
    }

    /** Libellé au-dessus d'un champ. Un « * » signale un champ obligatoire (BNF-03). */
    public static JLabel libelle(String texte, boolean obligatoire) {
        JLabel label = new JLabel(obligatoire ? "<html>" + texte + " <font color='#D64545'>*</font></html>" : texte);
        label.setFont(police(Font.BOLD, 13));
        label.setForeground(TEXTE);
        return label;
    }

    /** Zone d'erreur rouge sous un champ (vide tant qu'il n'y a pas d'erreur). */
    public static JLabel erreur() {
        JLabel label = new JLabel(" ");
        label.setFont(police(Font.PLAIN, 12));
        label.setForeground(ROUGE);
        return label;
    }

    // ------------------------------------------------------------------ champs

    public static JTextField champ() {
        JTextField champ = new JTextField();
        styliserChamp(champ);
        return champ;
    }

    public static JPasswordField champMotDePasse() {
        JPasswordField champ = new JPasswordField();
        styliserChamp(champ);
        return champ;
    }

    public static void styliserChamp(JTextField champ) {
        champ.setFont(police(Font.PLAIN, 14));
        champ.setForeground(TEXTE);
        champ.setBackground(CARTE);
        champ.setCaretColor(BLEU);
        champ.setPreferredSize(new Dimension(260, 38));
        champ.setBorder(bordureChamp(false));
    }

    public static <T> void styliserListe(JComboBox<T> liste) {
        liste.setFont(police(Font.PLAIN, 14));
        liste.setBackground(CARTE);
        liste.setPreferredSize(new Dimension(260, 38));
    }

    /** Bordure arrondie d'un champ : grise, ou rouge si le champ contient une erreur. */
    public static Border bordureChamp(boolean enErreur) {
        return BorderFactory.createCompoundBorder(
                new BordureArrondie(enErreur ? ROUGE : BORDURE, 10),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    // ------------------------------------------------------------------ conteneurs

    /** Carte blanche à bord arrondi qui contient un formulaire ou un tableau. */
    public static JPanel carte() {
        JPanel carte = new JPanel();
        carte.setBackground(CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                new BordureArrondie(BORDURE, ARRONDI),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        return carte;
    }

    /** Applique le style « tableau simple » de la charte. */
    public static void styliserTableau(JTable table) {
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDURE);
        table.setSelectionBackground(BLEU_CLAIR);
        table.setSelectionForeground(TEXTE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setBackground(CARTE);
        table.setForeground(TEXTE);
        // Clic dans la partie vide du tableau : désélectionner.
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (table.rowAtPoint(e.getPoint()) < 0) {
                    table.clearSelection();
                }
            }
        });
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader entete = table.getTableHeader();
        entete.setReorderingAllowed(false);
        entete.setPreferredSize(new Dimension(0, 38));
        DefaultTableCellRenderer rendu = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur, boolean selection,
                                                           boolean focus, int ligne, int colonne) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, valeur, false, false, ligne, colonne);
                label.setFont(police(Font.BOLD, 13));
                label.setForeground(BLEU);
                label.setBackground(BLEU_CLAIR);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return label;
            }
        };
        entete.setDefaultRenderer(rendu);

        // Un peu de marge à gauche dans chaque cellule.
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur, boolean selection,
                                                           boolean focus, int ligne, int colonne) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, valeur, selection, false,
                        ligne, colonne);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return label;
            }
        });
    }

    public static JScrollPane defilement(Component contenu) {
        JScrollPane scroll = new JScrollPane(contenu);
        scroll.setBorder(BorderFactory.createLineBorder(BORDURE));
        scroll.getViewport().setBackground(CARTE);
        return scroll;
    }

    private static String choisirPolice() {
        String[] preferees = {"Segoe UI", "Helvetica Neue", "Arial"};
        String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferee : preferees) {
            for (String disponible : disponibles) {
                if (disponible.equalsIgnoreCase(preferee)) {
                    return disponible;
                }
            }
        }
        return "SansSerif";
    }
}