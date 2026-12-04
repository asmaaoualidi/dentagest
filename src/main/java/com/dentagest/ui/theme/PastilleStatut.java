package com.dentagest.ui.theme;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/**
 * Affiche un statut sous forme de pastille colorée, avec le statut écrit en toutes lettres (charte).
 * Utilisable par tous les modules : il suffit de fournir le texte et la couleur.
 */
public class PastilleStatut extends JLabel implements TableCellRenderer {

    private static final long serialVersionUID = 1L;

    /** Donne la couleur et le texte de la pastille à partir de la valeur de la cellule. */
    public interface Choix {
        Color couleur(Object valeur);

        String texte(Object valeur);
    }

    private final Choix choix;
    private Color couleur = Theme.GRIS;

    public PastilleStatut(Choix choix) {
        this.choix = choix;
        setFont(Theme.police(Font.BOLD, 12));
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                   boolean focus, int ligne, int colonne) {
        couleur = choix.couleur(valeur);
        setText(choix.texte(valeur));
        setForeground(couleur.darker());
        setBackground(selection ? Theme.BLEU_CLAIR : Theme.CARTE);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        int largeurTexte = g2.getFontMetrics(getFont()).stringWidth(getText());
        int hauteur = 24;
        int largeur = largeurTexte + 34;
        int x = 12;
        int y = (getHeight() - hauteur) / 2;
        // Fond de la pastille : couleur très claire
        g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 40));
        g2.fillRoundRect(x, y, largeur, hauteur, hauteur, hauteur);
        // Point de couleur
        g2.setColor(couleur);
        g2.fillOval(x + 10, y + 8, 8, 8);
        // Texte
        g2.setColor(getForeground());
        g2.setFont(getFont());
        int base = y + (hauteur + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
        g2.drawString(getText(), x + 24, base);
        g2.dispose();
    }
}
