package com.dentagest.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Charte graphique DentaGest (Chapitre 3 du cahier des charges). */
public final class Theme {

    public static final Color BLEU = new Color(0x0076A8);
    public static final Color BLEU_CLAIR = new Color(0xCFE8F7);
    public static final Color FOND = new Color(0xF2F2F2);
    public static final Color BLANC = Color.WHITE;
    public static final Color TEXTE = new Color(0x1F2937);
    public static final Color GRIS = new Color(0x757575);
    public static final Color VERT = new Color(0x2E7D32);
    public static final Color JAUNE = new Color(0xF9A825);
    public static final Color ROUGE = new Color(0xC62828);
    public static final Font POLICE = new Font("SansSerif", Font.PLAIN, 13);

    private Theme() {
    }

    /** À appeler une seule fois, AVANT de créer la moindre fenêtre. */
    public static void appliquer() {
        System.setProperty("swing.boldMetal", "false");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // on garde le style par défaut
        }
        UIManager.put("Panel.background", FOND);
        UIManager.put("OptionPane.background", FOND);
        UIManager.put("TabbedPane.background", FOND);
        UIManager.put("TabbedPane.selected", BLEU_CLAIR);
        UIManager.put("ProgressBar.foreground", BLEU);
        UIManager.put("Label.foreground", TEXTE);
        for (String cle : new String[]{"Label.font", "TextField.font", "ComboBox.font", "TabbedPane.font",
                "Table.font", "TableHeader.font", "TitledBorder.font", "ProgressBar.font"}) {
            UIManager.put(cle, POLICE);
        }
    }

    public static JLabel titre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(POLICE.deriveFont(Font.BOLD, 22f));
        l.setForeground(BLEU);
        return l;
    }

    /** Bouton arrondi : principal (plein bleu) ou secondaire (blanc, bordure bleue). */
    public static JButton bouton(String texte, boolean principal) {
        return new BoutonArrondi(texte, principal);
    }

    public static JTable tableau(DefaultTableModel modele) {
        JTable t = new JTable(modele);
        t.setRowHeight(28);
        t.setFont(POLICE);
        t.setForeground(TEXTE);
        t.setBackground(BLANC);
        t.setGridColor(new Color(0xE0E6EA));
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(BLEU_CLAIR);
        t.setSelectionForeground(TEXTE);
        t.getTableHeader().setDefaultRenderer(new EnTete());
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Carte blanche avec un titre gris et une valeur au centre. */
    public static JPanel carte(String titre, JLabel valeur) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(BLANC);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D7DE)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel t = new JLabel(titre, SwingConstants.CENTER);
        t.setForeground(GRIS);
        p.add(t, BorderLayout.NORTH);
        p.add(valeur, BorderLayout.CENTER);
        return p;
    }

    /** Couleur de la pastille d'un statut de facture (le texte reste écrit à côté). */
    public static Color couleurStatut(String statut) {
        return switch (statut) {
            case "PAYEE" -> VERT;
            case "PARTIELLEMENT_PAYEE" -> JAUNE;
            case "NON_PAYEE" -> ROUGE;
            default -> GRIS;
        };
    }

    public static Icon pastille(Color couleur) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(couleur);
                g2.fillOval(x, y, 12, 12);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 12;
            }

            @Override
            public int getIconHeight() {
                return 12;
            }
        };
    }

    // ---- Composants internes

    private static final class EnTete extends DefaultTableCellRenderer {
        EnTete() {
            setHorizontalAlignment(CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setBackground(BLEU);
            setForeground(Color.WHITE);
            setFont(POLICE.deriveFont(Font.BOLD));
            setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
            return this;
        }
    }

    private static final class BoutonArrondi extends JButton {
        private final boolean principal;

        BoutonArrondi(String texte, boolean principal) {
            super(texte);
            this.principal = principal;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(POLICE.deriveFont(Font.BOLD));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(getText()) + 36, fm.getHeight() + 16);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fond;
            Color texte;
            if (!isEnabled()) {
                fond = new Color(0xCFD8DC);
                texte = new Color(0x78909C);
            } else if (principal) {
                fond = getModel().isPressed() ? BLEU.darker()
                        : getModel().isRollover() ? new Color(0x0A8BC4) : BLEU;
                texte = Color.WHITE;
            } else {
                fond = getModel().isPressed() ? BLEU_CLAIR
                        : getModel().isRollover() ? new Color(0xE8F3FA) : BLANC;
                texte = BLEU;
            }
            g2.setColor(fond);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            if (!principal && isEnabled()) {
                g2.setColor(BLEU);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            }
            g2.setColor(texte);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }
}
