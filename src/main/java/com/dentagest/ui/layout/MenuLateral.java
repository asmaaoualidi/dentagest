package com.dentagest.ui.layout;

import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Menu latéral bleu (#0076A8). L'élément actif est en bleu clair (#CFE8F7).
 * Il ne contient que les entrées autorisées pour le rôle courant.
 */
public class MenuLateral extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Map<String, JButton> boutons = new LinkedHashMap<>();
    private String pageActive;

    public MenuLateral(List<EntreeMenu> entrees, Consumer<String> navigation) {
        super(new BorderLayout());
        setBackground(Theme.BLEU);
        setPreferredSize(new Dimension(230, 0));
        setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        // Logo du cahier des charges
        JLabel marque = new JLabel(LogoDentaGest.complet(200));
        marque.setHorizontalAlignment(SwingConstants.LEFT);
        marque.setBorder(BorderFactory.createEmptyBorder(0, 1, 26, 0));
        add(marque, BorderLayout.NORTH);

        JPanel liste = new JPanel(new GridLayout(0, 1, 0, 6));
        liste.setOpaque(false);
        for (EntreeMenu entree : entrees) {
            JButton bouton = creerBouton(entree, navigation);
            boutons.put(entree.page(), bouton);
            liste.add(bouton);
        }
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(liste, BorderLayout.NORTH);
        add(haut, BorderLayout.CENTER);

        JLabel version = new JLabel("Version 1.0 • EMSI Rabat");
        version.setFont(Theme.police(Font.PLAIN, 11));
        version.setForeground(Theme.BLEU_CLAIR);
        version.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        add(version, BorderLayout.SOUTH);
    }

    /** Met en évidence l'entrée de la page affichée. */
    public void activer(String page) {
        pageActive = page;
        for (Map.Entry<String, JButton> entree : boutons.entrySet()) {
            boolean active = entree.getKey().equals(page);
            entree.getValue().setForeground(active ? Theme.BLEU : Color.WHITE);
            entree.getValue().repaint();
        }
    }

    private JButton creerBouton(EntreeMenu entree, Consumer<String> navigation) {
        JButton bouton = new JButton(entree.libelle()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (entree.page().equals(pageActive)) {
                    g2.setColor(Theme.BLEU_CLAIR);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                } else if (getModel().isRollover()) {
                    g2.setColor(Theme.BLEU_FONCE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bouton.setHorizontalAlignment(SwingConstants.LEFT);
        bouton.setFont(Theme.police(Font.BOLD, 14));
        bouton.setForeground(Color.WHITE);
        bouton.setContentAreaFilled(false);
        bouton.setBorderPainted(false);
        bouton.setFocusPainted(false);
        bouton.setOpaque(false);
        bouton.setRolloverEnabled(true);
        bouton.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                bouton.repaint();
            }
        });
        bouton.addActionListener(e -> navigation.accept(entree.page()));
        return bouton;
    }
}
