package com.dentagest.ui.view;

import com.dentagest.dto.PointGraphiqueDto;
import com.dentagest.ui.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.List;
import javax.swing.JPanel;

/** Graphique en anneau avec légende : une part par point, couleur choisie selon la clé (statut de facture). */
public class AnneauPanel extends JPanel {

    private final String titre;
    private final String texteVide;
    private final String unite;
    private List<PointGraphiqueDto> points = List.of();

    public AnneauPanel(String titre, String texteVide, String unite) {
        this.titre = titre;
        this.texteVide = texteVide;
        this.unite = unite;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 210));
    }

    public void setDonnees(List<PointGraphiqueDto> donnees) {
        this.points = donnees == null ? List.of() : donnees;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(Theme.BLANC);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.setColor(new Color(0xD0D7DE));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

        g2.setColor(Theme.TEXTE);
        g2.setFont(Theme.POLICE.deriveFont(Font.BOLD, 13f));
        g2.drawString(titre, 14, 24);

        long total = points.stream().mapToLong(p -> p.valeur().longValue()).sum();
        if (total <= 0) {
            g2.setColor(Theme.GRIS);
            g2.setFont(Theme.POLICE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texteVide, (w - fm.stringWidth(texteVide)) / 2, h / 2 + 18);
            g2.dispose();
            return;
        }

        int diametre = Math.min(h - 62, w * 2 / 5 - 10);
        int x0 = 16;
        int y0 = 40 + (h - 40 - 16 - diametre) / 2;
        double depart = 90;
        for (PointGraphiqueDto p : points) {
            double etendue = -360.0 * p.valeur().longValue() / total;
            g2.setColor(Theme.couleurStatut(p.cle()));
            g2.fill(new Arc2D.Double(x0, y0, diametre, diametre, depart, etendue, Arc2D.PIE));
            depart += etendue;
        }
        int trou = (int) (diametre * 0.58);
        g2.setColor(Theme.BLANC);
        g2.fill(new Ellipse2D.Double(x0 + (diametre - trou) / 2.0, y0 + (diametre - trou) / 2.0, trou, trou));

        g2.setColor(Theme.TEXTE);
        g2.setFont(Theme.POLICE.deriveFont(Font.BOLD, 18f));
        FontMetrics fm = g2.getFontMetrics();
        String centre = String.valueOf(total);
        g2.drawString(centre, x0 + (diametre - fm.stringWidth(centre)) / 2, y0 + diametre / 2 + 2);
        g2.setFont(Theme.POLICE.deriveFont(Font.PLAIN, 11f));
        g2.setColor(Theme.GRIS);
        fm = g2.getFontMetrics();
        g2.drawString(unite, x0 + (diametre - fm.stringWidth(unite)) / 2, y0 + diametre / 2 + 16);

        int xl = x0 + diametre + 18;
        int yl = y0 + Math.max(0, (diametre - points.size() * 24) / 2) + 10;
        g2.setFont(Theme.POLICE.deriveFont(Font.PLAIN, 12f));
        for (PointGraphiqueDto p : points) {
            g2.setColor(Theme.couleurStatut(p.cle()));
            g2.fillRoundRect(xl, yl - 9, 11, 11, 4, 4);
            g2.setColor(Theme.TEXTE);
            g2.drawString(p.libelle() + " : " + p.valeur().longValue(), xl + 18, yl);
            yl += 24;
        }
        g2.dispose();
    }
}
