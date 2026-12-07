package com.dentagest.ui.medicament;

import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.ui.contrellers.MedicamentController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Fenêtre de saisie d'un médicament du catalogue : création ou modification (BF-21). */
public class MedicamentFormDialog extends JDialog {

    public enum Mode { CREATION, MODIFICATION }

    private static final long serialVersionUID = 1L;

    private final MedicamentController controller;
    private final MedicamentDto medicament;
    private final Mode mode;
    private final JPanel contenu = new JPanel(new BorderLayout(0, 16));
    private final Formulaire formulaire = new Formulaire();
    private final JTextField nom = Theme.champ();
    private final JTextField forme = Theme.champ();
    private final JTextField dosage = Theme.champ();
    private boolean enregistre;

    public MedicamentFormDialog(Window parent, MedicamentController controller, MedicamentDto medicament, Mode mode) {
        super(parent, mode == Mode.CREATION ? "Nouveau médicament" : "Modifier le médicament",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.medicament = medicament;
        this.mode = mode;

        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre(mode == Mode.CREATION ? "Nouveau médicament" : "Modifier le médicament"),
                BorderLayout.NORTH);

        // Les clés « nom », « forme » et « dosage » sont celles de MedicamentFormValidatorImpl.
        formulaire.ajouterLarge("nom", "Nom du médicament", true, nom);
        formulaire.ajouter("forme", "Forme (gélule, comprimé...)", false, forme);
        formulaire.ajouter("dosage", "Dosage (500 mg...)", false, dosage);
        contenu.add(formulaire, BorderLayout.CENTER);

        BoutonArrondi annuler = new BoutonArrondi("Annuler", BoutonArrondi.Style.SECONDAIRE);
        annuler.addActionListener(e -> dispose());
        BoutonArrondi valider = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
        valider.addActionListener(e -> enregistrer());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(valider);
        contenu.add(boutons, BorderLayout.SOUTH);

        if (mode == Mode.MODIFICATION && medicament != null) {
            nom.setText(medicament.nom());
            forme.setText(medicament.forme() == null ? "" : medicament.forme());
            dosage.setText(medicament.dosage() == null ? "" : medicament.dosage());
        }

        setContentPane(contenu);
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean estEnregistre() {
        return enregistre;
    }

    private void enregistrer() {
        Resultat<MedicamentDto> resultat = mode == Mode.CREATION
                ? controller.creer(nom.getText(), forme.getText(), dosage.getText())
                : controller.modifier(medicament.idMedicament(), nom.getText(), forme.getText(), dosage.getText());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            enregistre = true;
            Messages.information(contenu, resultat.message());
            dispose();
        } else if (resultat.erreurs().isEmpty()) {
            Messages.erreur(contenu, resultat.message());
        }
    }
}
