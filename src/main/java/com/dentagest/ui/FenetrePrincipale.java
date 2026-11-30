package com.dentagest.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Fenêtre principale : menu latéral bleu selon le rôle, zone de travail claire. */
public class FenetrePrincipale extends JFrame {

    private final String role;
    private final CardLayout cartes = new CardLayout();
    private final JPanel contenu = new JPanel(cartes);
    private final JPanel menu = new JPanel();
    private final Map<String, ItemMenu> items = new LinkedHashMap<>();
    private final Map<String, Runnable> ouvertures = new LinkedHashMap<>();

    public FenetrePrincipale(String role) {
        super("DentaGest - " + role);
        this.role = role;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Theme.BLEU);
        menu.setPreferredSize(new Dimension(230, 0));
        contenu.setBackground(Theme.FOND);

        setLayout(new BorderLayout());
        add(menu, BorderLayout.WEST);
        add(contenu, BorderLayout.CENTER);
        setSize(1150, 700);
        setLocationRelativeTo(null);
    }

    /** Ajoute une entrée de menu et son écran. « ouverture » est exécutée à chaque affichage (peut être null). */
    public void ajouterEcran(String libelle, JComponent ecran, Runnable ouverture) {
        contenu.add(ecran, libelle);
        ouvertures.put(libelle, ouverture);
        items.put(libelle, new ItemMenu(libelle, () -> selectionner(libelle)));
    }

    public void afficher() {
        menu.removeAll();
        menu.add(entete());
        menu.add(Box.createVerticalStrut(12));
        items.values().forEach(menu::add);
        menu.add(Box.createVerticalGlue());
        JLabel lblRole = new JLabel("Connecté : " + role);
        lblRole.setForeground(Theme.BLEU_CLAIR);
        lblRole.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(lblRole);
        if (!items.isEmpty()) {
            selectionner(items.keySet().iterator().next());
        }
        setVisible(true);
    }

    private void selectionner(String libelle) {
        items.forEach((nom, item) -> item.style(nom.equals(libelle)));
        cartes.show(contenu, libelle);
        Runnable ouverture = ouvertures.get(libelle);
        if (ouverture != null) {
            ouverture.run();
        }
    }

    private static JPanel entete() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 18));
        p.setBackground(Theme.BLEU);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        p.add(new LogoD());
        JLabel nom = new JLabel("DentaGest");
        nom.setForeground(Color.WHITE);
        nom.setFont(Theme.POLICE.deriveFont(Font.BOLD, 20f));
        p.add(nom);
        return p;
    }

    private static final class ItemMenu extends JLabel {
        ItemMenu(String texte, Runnable action) {
            super(texte);
            setOpaque(true);
            setFont(Theme.POLICE.deriveFont(Font.BOLD, 14f));
            setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 16));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            style(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        void style(boolean actif) {
            setBackground(actif ? Theme.BLEU_CLAIR : Theme.BLEU);
            setForeground(actif ? Theme.BLEU : Color.WHITE);
        }
    }

    /** Logo provisoire : un D dans un cercle (remplaçable par l'image du vrai logo). */
    private static final class LogoD extends JComponent {
        LogoD() {
            setPreferredSize(new Dimension(40, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(0, 0, 40, 40);
            g2.setColor(Theme.BLEU);
            g2.setFont(new Font("SansSerif", Font.BOLD, 26));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("D", (40 - fm.stringWidth("D")) / 2, (40 - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}