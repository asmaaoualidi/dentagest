package com.dentagest.ui.layout;

import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Bandeau en haut de la zone de travail : utilisateur courant, rôle et changement de profil. */
public class EnTete extends JPanel {

    private static final long serialVersionUID = 1L;

    public EnTete(Runnable changerMotDePasse, Runnable seDeconnecter) {
        super(new BorderLayout());
        setBackground(Theme.CARTE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDURE),
                BorderFactory.createEmptyBorder(12, 28, 12, 24)));

        JLabel cabinet = new JLabel("Cabinet dentaire • Espace de gestion");
        cabinet.setFont(Theme.police(Font.PLAIN, 13));
        cabinet.setForeground(Theme.TEXTE_SECONDAIRE);
        add(cabinet, BorderLayout.WEST);

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        droite.setOpaque(false);

        JPanel identite = new JPanel(new GridLayout(0, 1));
        identite.setOpaque(false);
        JLabel nom = new JLabel(UtilisateurCourant.getNomComplet(), SwingConstants.RIGHT);
        nom.setFont(Theme.police(Font.BOLD, 14));
        nom.setForeground(Theme.TEXTE);
        JLabel role = new JLabel(UtilisateurCourant.getRole().getLibelle(),
                SwingConstants.RIGHT);
        role.setFont(Theme.police(Font.PLAIN, 12));
        role.setForeground(Theme.BLEU);
        identite.add(nom);
        identite.add(role);

        BoutonArrondi motDePasse = new BoutonArrondi("Mot de passe", BoutonArrondi.Style.SECONDAIRE);
        motDePasse.addActionListener(e -> changerMotDePasse.run());
        BoutonArrondi deconnexion = new BoutonArrondi("Se déconnecter", BoutonArrondi.Style.SECONDAIRE);
        deconnexion.addActionListener(e -> seDeconnecter.run());

        droite.add(identite);
        droite.add(motDePasse);
        droite.add(deconnexion);
        add(droite, BorderLayout.EAST);
    }
}
