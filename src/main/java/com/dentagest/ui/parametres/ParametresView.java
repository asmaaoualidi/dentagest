package com.dentagest.ui.parametres;

import com.dentagest.config.Parametres;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/** Page « Paramètres ». */
public class ParametresView extends JPanel {

    private static final long serialVersionUID = 1L;

    public ParametresView(Runnable monProfil, Runnable changerMotDePasse, Runnable seDeconnecter) {
        super(new BorderLayout(0, 16));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        add(Theme.titre("Paramètres"), BorderLayout.NORTH);

        JSpinner minutes = new JSpinner(new SpinnerNumberModel(Parametres.minutesInactivite(), 1, 60, 1));
        BoutonArrondi enregistrer = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
        enregistrer.addActionListener(e -> {
            Parametres.enregistrer((Integer) minutes.getValue());
            Messages.information(this, "Paramètres enregistrés.");
        });

        JPanel champs = new JPanel(new GridLayout(0, 1, 0, 8));
        champs.setOpaque(false);
        champs.add(new JLabel("Déconnexion après inactivité (minutes), à la prochaine connexion"));
        champs.add(minutes);
        champs.add(enregistrer);

        champs.add(new JLabel("Mon compte"));
        champs.add(bouton("Mon profil", monProfil));
        champs.add(bouton("Mot de passe", changerMotDePasse));
        champs.add(bouton("Se déconnecter", seDeconnecter));

        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout());
        carte.add(champs, BorderLayout.NORTH);
        add(carte, BorderLayout.CENTER);
    }

    private static BoutonArrondi bouton(String texte, Runnable action) {
        BoutonArrondi b = new BoutonArrondi(texte, BoutonArrondi.Style.SECONDAIRE);
        b.addActionListener(e -> action.run());
        return b;
    }
}