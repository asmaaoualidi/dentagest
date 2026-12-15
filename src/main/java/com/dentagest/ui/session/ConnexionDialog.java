package com.dentagest.ui.session;

import com.dentagest.ui.contrellers.AuthController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Écran de connexion (maquette E-01, BF-01) : login, mot de passe masqué,
 * case « Se souvenir de moi » et bouton « Se connecter ».
 * Le rôle n'est pas choisi ici : il vient du compte (E-01).
 */
public class ConnexionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AuthController controller;
    private final JTextField champLogin = Theme.champ();
    private final JPasswordField champMotDePasse = Theme.champMotDePasse();
    private final JCheckBox seSouvenir = new JCheckBox("Se souvenir de moi");
    private final JLabel erreur = Theme.erreur();
    private boolean sessionOuverte;

    public ConnexionDialog(AuthController controller) {
        super((java.awt.Frame) null, "DentaGest — Connexion", true);
        this.controller = controller;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.setBackground(Theme.CARTE);

        // Bandeau bleu à gauche, comme le menu latéral
        JPanel bandeau = new JPanel();
        bandeau.setLayout(new BoxLayout(bandeau, BoxLayout.Y_AXIS));
        bandeau.setBackground(Theme.BLEU);
        bandeau.setPreferredSize(new Dimension(250, 0));
        bandeau.setBorder(BorderFactory.createEmptyBorder(34, 26, 26, 26));
        JLabel logo = new JLabel(LogoDentaGest.complet(198));
        JLabel slogan = new JLabel("<html>Gestion du cabinet dentaire</html>");
        slogan.setFont(Theme.police(Font.PLAIN, 13));
        slogan.setForeground(Theme.BLEU_CLAIR);
        bandeau.add(logo);
        bandeau.add(Box.createVerticalStrut(14));
        bandeau.add(slogan);
        contenu.add(bandeau, BorderLayout.WEST);

        // Partie droite : le formulaire, champs les uns sous les autres
        JPanel formulaire = new JPanel();
        formulaire.setLayout(new BoxLayout(formulaire, BoxLayout.Y_AXIS));
        formulaire.setOpaque(false);
        formulaire.setBorder(BorderFactory.createEmptyBorder(34, 34, 26, 34));
        ajouter(formulaire, Theme.titre("Connexion"));
        ajouter(formulaire, Theme.sousTitre("Saisissez vos identifiants pour ouvrir votre session."));
        formulaire.add(Box.createVerticalStrut(22));
        ajouter(formulaire, Theme.libelle("Login", true));
        formulaire.add(Box.createVerticalStrut(6));
        ajouter(formulaire, champLogin);
        formulaire.add(Box.createVerticalStrut(14));
        ajouter(formulaire, Theme.libelle("Mot de passe", true));
        formulaire.add(Box.createVerticalStrut(6));
        ajouter(formulaire, champMotDePasse);
        formulaire.add(Box.createVerticalStrut(10));
        seSouvenir.setOpaque(false);
        seSouvenir.setFont(Theme.police(Font.PLAIN, 13));
        seSouvenir.setForeground(Theme.TEXTE);
        ajouter(formulaire, seSouvenir);
        formulaire.add(Box.createVerticalStrut(6));
        ajouter(formulaire, erreur);
        formulaire.add(Box.createVerticalGlue());

        BoutonArrondi connecter = new BoutonArrondi("Se connecter", BoutonArrondi.Style.PRINCIPAL);
        connecter.addActionListener(e -> connecter());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(connecter);
        ajouter(formulaire, bas);

        contenu.add(formulaire, BorderLayout.CENTER);
        setContentPane(contenu);
        getRootPane().setDefaultButton(connecter); // la touche Entrée lance la connexion
        setSize(780, 470);
        setLocationRelativeTo(null);
    }

    /** Vrai si la connexion a réussi (sinon l'application se ferme). */
    public boolean estSessionOuverte() {
        return sessionOuverte;
    }

    private void connecter() {
        Resultat<Void> resultat = controller.connecter(champLogin.getText(), champMotDePasse.getPassword(),
                seSouvenir.isSelected());
        if (!resultat.succes()) {
            erreur.setText(resultat.message());
            champMotDePasse.setText(""); // on efface le mot de passe après un échec
            champMotDePasse.requestFocusInWindow();
            return;
        }
        sessionOuverte = true;
        dispose();
    }

    /** Ajoute un composant aligné à gauche et aussi large que le formulaire. */
    private static void ajouter(JPanel panneau, JComponent composant) {
        composant.setAlignmentX(Component.LEFT_ALIGNMENT);
        composant.setMaximumSize(new Dimension(Integer.MAX_VALUE, composant.getPreferredSize().height));
        panneau.add(composant);
    }
}
