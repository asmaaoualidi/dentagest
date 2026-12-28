package com.dentagest.ui.view;

import com.dentagest.dto.PointGraphiqueDto;
import com.dentagest.ui.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import javax.swing.JPanel;

/** Graphique en barres dessiné à la main : une barre par point, valeur au-dessus, libellé en dessous. */
public class HistogrammePanel extends JPanel {

    private final String titre;
    private final Color couleur;
    private List<PointGraphiqueDto> points = List.of();

    public HistogrammePanel(String titre, Color couleur) {
        this.titre = titre;
        this.couleur = couleur;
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

        int marge = 14;
        int haut = 44;
        int bas = 30;
        int zoneL = w - 2 * marge;
        int zoneH = h - haut - bas;
        BigDecimal max = points.stream().map(PointGraphiqueDto::valeur)
                .max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

        if (points.isEmpty() || max.signum() <= 0) {
            g2.setColor(Theme.GRIS);
            g2.setFont(Theme.POLICE);
            String vide = "Aucune donnée sur la période";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(vide, (w - fm.stringWidth(vide)) / 2, haut + zoneH / 2);
            g2.dispose();
            return;
        }

        int n = points.size();
        int pas = zoneL / n;
        int largeur = Math.max(8, pas * 6 / 10);
        int base = haut + zoneH;

        g2.setColor(new Color(0xE0E6EA));
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(marge, base, w - marge, base);

        for (int i = 0; i < n; i++) {
            PointGraphiqueDto p = points.get(i);
            int x = marge + i * pas + (pas - largeur) / 2;
            double ratio = p.valeur().doubleValue() / max.doubleValue();
            int hauteur = (int) Math.round(ratio * (zoneH - 16));
            if (p.valeur().signum() > 0 && hauteur < 3) {
                hauteur = 3;
            }
            if (hauteur > 0) {
                g2.setColor(couleur);
                g2.fillRoundRect(x, base - hauteur, largeur, hauteur, 6, 6);
                g2.fillRect(x, base - Math.min(hauteur, 6), largeur, Math.min(hauteur, 6));
            }

            g2.setFont(Theme.POLICE.deriveFont(Font.BOLD, 11f));
            FontMetrics fm = g2.getFontMetrics();
            if (p.valeur().signum() > 0) {
                String valeur = p.valeur().setScale(0, RoundingMode.HALF_UP).toPlainString();
                g2.setColor(Theme.TEXTE);
                g2.drawString(valeur, x + (largeur - fm.stringWidth(valeur)) / 2, base - hauteur - 4);
            }

            g2.setFont(Theme.POLICE.deriveFont(Font.PLAIN, 11f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.GRIS);
            g2.drawString(p.libelle(), x + (largeur - fm.stringWidth(p.libelle())) / 2, base + 16);
        }
        g2.dispose();
    }
}
