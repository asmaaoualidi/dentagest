package com.dentagest.ui.antecedent;

import com.dentagest.domain.CategorieAntecedent;
import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.antecedent.AntecedentRequest;
import com.dentagest.ui.contrellers.AntecedentController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Formulaire d'un antécédent de la liste de référence : nom et catégorie (BF-11). */
public class AntecedentFormDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AntecedentController controller;
    private final AntecedentDto antecedent; // null = création
    private final Formulaire formulaire = new Formulaire();
    private final JLabel messageGlobal = Theme.erreur();
    private final JTextField nom = Theme.champ();
    private final JComboBox<CategorieAntecedent> categorie = new JComboBox<>(CategorieAntecedent.values());

    private boolean enregistre;

    public AntecedentFormDialog(Window parent, AntecedentController controller, AntecedentDto antecedent) {
        super(parent, antecedent == null ? "Nouvel antécédent" : "Modifier l'antécédent",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.antecedent = antecedent;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre(antecedent == null ? "Nouvel antécédent" : "Modifier « " + antecedent.nom() + " »"));
        titres.add(Theme.sousTitre("Un antécédent n'est enregistré qu'une seule fois dans la liste de référence."));
        contenu.add(titres, BorderLayout.NORTH);

        Theme.styliserListe(categorie);
        formulaire.ajouter("nom", "Nom", true, nom);
        formulaire.ajouter("categorie", "Catégorie", true, categorie);
        contenu.add(formulaire, BorderLayout.CENTER);

        BoutonArrondi annuler = new BoutonArrondi("Annuler", BoutonArrondi.Style.SECONDAIRE);
        annuler.addActionListener(e -> dispose());
        BoutonArrondi enregistrer = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
        enregistrer.addActionListener(e -> enregistrer());
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(messageGlobal, BorderLayout.WEST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(enregistrer);
        bas.add(boutons, BorderLayout.EAST);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
        getRootPane().setDefaultButton(enregistrer);
        if (antecedent == null) {
            categorie.setSelectedIndex(-1);
        } else {
            nom.setText(antecedent.nom());
            categorie.setSelectedItem(antecedent.categorie());
        }
        setMinimumSize(new Dimension(560, 0));
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean estEnregistre() {
        return enregistre;
    }

    private void enregistrer() {
        AntecedentRequest request = new AntecedentRequest(nom.getText(),
                (CategorieAntecedent) categorie.getSelectedItem());
        Resultat<AntecedentDto> resultat = antecedent == null
                ? controller.creer(request)
                : controller.modifier(antecedent.idAntecedent(), request);
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            enregistre = true;
            Messages.information(this, resultat.message());
            dispose();
        } else {
            messageGlobal.setText(resultat.message());
            pack();
        }
    }
}
