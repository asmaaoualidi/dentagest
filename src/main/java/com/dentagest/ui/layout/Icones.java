package com.dentagest.ui.layout;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** Icônes du menu, dessinées en Java : aucun fichier image à ajouter. Elles prennent la couleur du texte. */
public final class Icones implements Icon {

    private static final int TAILLE = 20;

    private final String page;

    private Icones(String page) {
        this.page = page;
    }

    public static Icon de(String page) {
        return new Icones(page);
    }

    @Override
    public int getIconWidth() {
        return TAILLE;
    }

    @Override
    public int getIconHeight() {
        return TAILLE;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.getForeground());
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.translate(x, y);
        switch (page) {
            case "HOME","HOME_ADMIN" -> { // maison
                g2.drawPolyline(new int[]{2, 10, 18}, new int[]{9, 2, 9}, 3);
                g2.drawPolyline(new int[]{4, 4, 16, 16}, new int[]{8, 18, 18, 8}, 4);
                g2.drawRect(8, 12, 4, 6);
            }
            case "UTILISATEURS" -> { // deux personnes
                g2.drawOval(4, 2, 7, 7);
                g2.drawArc(1, 11, 13, 13, 0, 180);
                g2.drawArc(10, 3, 6, 6, -90, 180);
                g2.drawArc(9, 11, 10, 12, 0, 80);
            }
            case "CABINET" -> { // bâtiment avec une croix
                g2.drawRect(3, 3, 14, 15);
                g2.drawLine(10, 6, 10, 12);
                g2.drawLine(7, 9, 13, 9);
                g2.drawLine(9, 15, 11, 15);
            }
            case "PATIENTS" -> { // une personne
                g2.drawOval(6, 2, 8, 8);
                g2.drawArc(3, 12, 14, 13, 0, 180);
            }
            case "ANTECEDENTS" -> { // presse-papiers
                g2.drawRoundRect(4, 4, 12, 15, 3, 3);
                g2.drawRect(7, 2, 6, 3);
                g2.drawLine(7, 9, 13, 9);
                g2.drawLine(7, 12, 13, 12);
                g2.drawLine(7, 15, 11, 15);
            }
            case "RENDEZ_VOUS" -> { // calendrier
                g2.drawRoundRect(2, 4, 16, 14, 3, 3);
                g2.drawLine(2, 8, 18, 8);
                g2.drawLine(6, 2, 6, 5);
                g2.drawLine(14, 2, 14, 5);
                g2.fillRect(6, 11, 3, 3);
                g2.fillRect(11, 11, 3, 3);
            }
            case "CATALOGUE" -> { // livre
                g2.drawRoundRect(4, 2, 12, 16, 3, 3);
                g2.drawLine(7, 2, 7, 18);
                g2.drawLine(10, 6, 13, 6);
            }
            case "ACTES" -> { // dent
                g2.drawPolygon(new int[]{3, 6, 10, 14, 17, 16, 14, 12, 10, 8, 6, 4},
                        new int[]{5, 2, 4, 2, 5, 10, 18, 18, 12, 18, 18, 10}, 12);
            }
            case "MEDICAMENTS" -> { // gélule
                g2.rotate(-Math.PI / 4, 10, 10);
                g2.drawRoundRect(2, 6, 16, 8, 8, 8);
                g2.drawLine(10, 6, 10, 14);
            }
            case "FINANCES" -> { // portefeuille
                g2.drawRoundRect(2, 5, 16, 12, 3, 3);
                g2.drawLine(4, 5, 14, 2);
                g2.drawLine(14, 2, 15, 5);
                g2.drawRect(12, 9, 6, 4);
            }
            default -> g2.drawOval(7, 7, 6, 6);
        }
        g2.dispose();
    }
}