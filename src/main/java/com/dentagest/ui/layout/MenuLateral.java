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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    /** Pages regroupées dans la liste déroulante « Catalogue ». */
    private static final Set<String> PAGES_CATALOGUE = Set.of("ANTECEDENTS", "ACTES", "MEDICAMENTS");
    private final List<JButton> sousBoutons = new ArrayList<>();
    private JButton boutonCatalogue;

    public MenuLateral(List<EntreeMenu> entrees, Consumer<String> navigation) {
        super(new BorderLayout());
        setBackground(Theme.BLEU);
        setPreferredSize(new Dimension(255, 0));
        setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        // Logo du cahier des charges
        JLabel marque = new JLabel(LogoDentaGest.complet(200));
        marque.setHorizontalAlignment(SwingConstants.LEFT);
        marque.setBorder(BorderFactory.createEmptyBorder(0, 1, 26, 0));
        add(marque, BorderLayout.NORTH);

        // GridBagLayout : un bouton masqué ne laisse pas de vide dans le menu.
        JPanel liste = new JPanel(new GridBagLayout());
        liste.setOpaque(false);
        for (EntreeMenu entree : entrees) {
            JButton bouton = creerBouton(entree, navigation);
            boutons.put(entree.page(), bouton);
            if (PAGES_CATALOGUE.contains(entree.page())) {
                if (boutonCatalogue == null) {
                    boutonCatalogue = creerBoutonCatalogue();
                    ajouter(liste, boutonCatalogue);
                }
                bouton.setBorder(BorderFactory.createEmptyBorder(9, 34, 9, 16));
                bouton.setVisible(false);
                // Placé sous « Catalogue », même si d'autres pages sont entre les deux dans la liste.
                ajouter(liste, bouton);
                liste.setComponentZOrder(bouton,
                        liste.getComponentZOrder(boutonCatalogue) + sousBoutons.size() + 1);
                sousBoutons.add(bouton);
            } else {
                ajouter(liste, bouton);
            }
        }
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(liste, BorderLayout.NORTH);
        add(haut, BorderLayout.CENTER);
    }

    /** Met en évidence l'entrée de la page affichée. */
    public void activer(String page) {
        pageActive = page;
        if (PAGES_CATALOGUE.contains(page)) {
            ouvrirCatalogue(true);
        }
        for (Map.Entry<String, JButton> entree : boutons.entrySet()) {
            boolean active = entree.getKey().equals(page);
            entree.getValue().setForeground(active ? Theme.BLEU : Color.WHITE);
            entree.getValue().repaint();
        }
    }

    private void ajouter(JPanel liste, JButton bouton) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 6, 0);
        liste.add(bouton, c);
    }

    /** Titre « Catalogue » : un clic affiche ou masque Actes et Médicaments. */
    private JButton creerBoutonCatalogue() {
        // La flèche est dessinée : le caractère « ▾ » s'affiche en carré avec certaines polices.
        JButton bouton = new JButton("Catalogue") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                boolean ouvert = !sousBoutons.isEmpty() && sousBoutons.get(0).isVisible();
                int x = getWidth() - 26;
                int y = getHeight() / 2;
                int sens = ouvert ? -1 : 1;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getForeground());
                g2.fillPolygon(new int[]{x, x + 10, x + 5},
                        new int[]{y - 3 * sens, y - 3 * sens, y + 3 * sens}, 3);
                g2.dispose();
            }
        };
        bouton.setIcon(Icones.de("CATALOGUE"));
        bouton.setIconTextGap(10);
        bouton.setHorizontalAlignment(SwingConstants.LEFT);
        bouton.setFont(Theme.police(Font.BOLD, 14));
        bouton.setForeground(Color.WHITE);
        bouton.setContentAreaFilled(false);
        bouton.setBorderPainted(false);
        bouton.setFocusPainted(false);
        bouton.setOpaque(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.addActionListener(e -> ouvrirCatalogue(!sousBoutons.get(0).isVisible()));
        return bouton;
    }

    private void ouvrirCatalogue(boolean ouvert) {
        sousBoutons.forEach(b -> b.setVisible(ouvert));
        revalidate();
        repaint();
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
        bouton.setIcon(Icones.de(entree.page()));
        bouton.setIconTextGap(10);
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