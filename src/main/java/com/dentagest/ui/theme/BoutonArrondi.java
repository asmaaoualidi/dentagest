package com.dentagest.ui.theme;

import com.dentagest.ui.layout.Icones;
import javax.swing.Icon;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Bouton arrondi de la charte DentaGest.
 * PRINCIPAL : fond bleu, texte blanc. SECONDAIRE : fond blanc, bord et texte bleus. DANGER : rouge.
 */
public class BoutonArrondi extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Style { PRINCIPAL, SECONDAIRE, DANGER }

    private final Style style;
    private boolean survol;

    public BoutonArrondi(String texte, Style style) {
        super(texte);
        this.style = style;
        Icon icone = Icones.pourBouton(texte);
        if (icone != null) {
            setIcon(icone);
            setIconTextGap(8);
            if (texte.startsWith("+ ")) {
                setText(texte.substring(2)); // l'icône remplace le « + » écrit
            }
        }
        setFont(Theme.police(Font.BOLD, 14));
        setForeground(style == Style.SECONDAIRE ? Theme.BLEU : Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                survol = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = false;
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension taille = super.getPreferredSize();
        return new Dimension(Math.max(taille.width, 110), Math.max(taille.height, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arrondi = getHeight();
        Color fond;
        Color bord;
        if (!isEnabled()) {
            fond = Theme.BORDURE;
            bord = Theme.BORDURE;
        } else if (style == Style.PRINCIPAL) {
            fond = survol ? Theme.BLEU_FONCE : Theme.BLEU;
            bord = fond;
        } else if (style == Style.DANGER) {
            fond = survol ? Theme.ROUGE.darker() : Theme.ROUGE;
            bord = fond;
        } else {
            fond = survol ? Theme.LIGNE_SURVOL : Color.WHITE;
            bord = Theme.BLEU;
        }
        g2.setColor(fond);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arrondi, arrondi);
        g2.setColor(bord);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arrondi, arrondi);
        g2.dispose();
        super.paintComponent(g);
    }
}