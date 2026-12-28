package com.dentagest.ui.patient;

import com.dentagest.domain.Sexe;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.ui.controller.PatientController;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.ChampDate;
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

/** Fiche patient : création, modification ou consultation (lecture seule). */
public class PatientFormDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public enum Mode { CREATION, MODIFICATION, CONSULTATION }

    private final PatientController controller;
    private final PatientDto patient;
    private final Mode mode;
    private final Formulaire formulaire = new Formulaire();
    private final JLabel messageGlobal = Theme.erreur();

    private final JTextField cin = Theme.champ();
    private final JTextField nom = Theme.champ();
    private final JTextField prenom = Theme.champ();
    private final ChampDate dateNaissance = new ChampDate(true); // texte ou calendrier
    private final JComboBox<Sexe> sexe = new JComboBox<>(Sexe.values());
    private final JTextField telephone = Theme.champ();
    private final JTextField adresse = Theme.champ();

    private boolean enregistre;

    public PatientFormDialog(Window parent, PatientController controller, PatientDto patient, Mode mode) {
        super(parent, titreFenetre(mode), ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.patient = patient;
        this.mode = mode;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre(mode == Mode.CREATION ? "Nouveau patient" : patient.nomComplet()));
        titres.add(Theme.sousTitre(mode == Mode.CONSULTATION
                ? "Fiche en lecture seule"
                : "Les champs marqués * sont obligatoires. Date : jj/mm/aaaa ou bouton « Calendrier »."));
        contenu.add(titres, BorderLayout.NORTH);

        Theme.styliserListe(sexe);
        boolean obligatoire = mode != Mode.CONSULTATION;
        formulaire.ajouter("cin", "CIN", obligatoire, cin);
        formulaire.ajouter("dateNaissance", "Date de naissance", obligatoire, dateNaissance);
        formulaire.ajouter("nom", "Nom", obligatoire, nom);
        formulaire.ajouter("prenom", "Prénom", obligatoire, prenom);
        formulaire.ajouter("sexe", "Sexe", obligatoire, sexe);
        formulaire.ajouter("telephone", "Téléphone", false, telephone);
        formulaire.ajouterLarge("adresse", "Adresse", false, adresse);
        contenu.add(formulaire, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(messageGlobal, BorderLayout.WEST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        BoutonArrondi fermer = new BoutonArrondi(mode == Mode.CONSULTATION ? "Fermer" : "Annuler",
                BoutonArrondi.Style.SECONDAIRE);
        fermer.addActionListener(e -> dispose());
        boutons.add(fermer);
        if (mode != Mode.CONSULTATION) {
            BoutonArrondi enregistrer = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
            enregistrer.addActionListener(e -> enregistrer());
            boutons.add(enregistrer);
            getRootPane().setDefaultButton(enregistrer);
        }
        bas.add(boutons, BorderLayout.EAST);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
        remplir();
        if (mode == Mode.CONSULTATION) {
            verrouiller();
        }
        setMinimumSize(new Dimension(620, 0));
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean estEnregistre() {
        return enregistre;
    }

    private static String titreFenetre(Mode mode) {
        switch (mode) {
            case CREATION:
                return "Nouveau patient";
            case MODIFICATION:
                return "Modifier le patient";
            default:
                return "Fiche patient";
        }
    }

    private void remplir() {
        if (patient == null) {
            sexe.setSelectedIndex(-1);
            return;
        }
        cin.setText(patient.cin());
        nom.setText(patient.nom());
        prenom.setText(patient.prenom());
        dateNaissance.setText(patient.dateNaissance() == null ? ""
                : PatientController.FORMAT_DATE.format(patient.dateNaissance()));
        sexe.setSelectedItem(patient.sexe());
        telephone.setText(patient.telephone() == null ? "" : patient.telephone());
        adresse.setText(patient.adresse() == null ? "" : patient.adresse());
    }

    private void verrouiller() {
        dateNaissance.verrouiller();
        JTextField[] champs = {cin, nom, prenom, telephone, adresse};
        for (JTextField champ : champs) {
            champ.setEditable(false);
            champ.setBackground(Theme.FOND);
        }
        sexe.setEnabled(false);
    }

    private void enregistrer() {
        Sexe sexeChoisi = (Sexe) sexe.getSelectedItem();
        Resultat<PatientDto> resultat;
        if (mode == Mode.CREATION) {
            resultat = controller.creer(cin.getText(), nom.getText(), prenom.getText(), dateNaissance.getText(),
                    sexeChoisi, telephone.getText(), adresse.getText());
        } else {
            resultat = controller.modifier(patient.idPatient(), cin.getText(), nom.getText(), prenom.getText(),
                    dateNaissance.getText(), sexeChoisi, telephone.getText(), adresse.getText());
        }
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
