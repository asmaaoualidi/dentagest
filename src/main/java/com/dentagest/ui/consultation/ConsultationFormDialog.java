package com.dentagest.ui.consultation;

import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.ui.contrellers.ActController;
import com.dentagest.ui.contrellers.ConsultationController;
import com.dentagest.ui.contrellers.PatientController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Saisie d'une consultation : création (dans un dossier) ou modification (BF-15). */
public class ConsultationFormDialog extends JDialog {

    public enum Mode { CREATION, MODIFICATION }

    private static final long serialVersionUID = 1L;

    private final ConsultationController controller;
    private final Long idDossier;
    private final ConsultationDto consultation;
    private final Mode mode;
    private final JPanel contenu = new JPanel(new BorderLayout(0, 16));
    private final Formulaire formulaire = new Formulaire();
    private final JTextField date = Theme.champ();
    private final JTextField diagnostic = Theme.champ();
    private final JTextField remarque = Theme.champ();
    private ConsultationDto resultatEnregistre;
    private final DefaultListModel<ActDto> modeleActes = new DefaultListModel<>();
    private final JList<ActDto> actes = new JList<>(modeleActes);

    public ConsultationFormDialog(Window parent, ConsultationController controller, Long idDossier,
                                  ConsultationDto consultation, Mode mode, ActController actController) {
        super(parent, mode == Mode.CREATION ? "Nouvelle consultation" : "Modifier la consultation",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.idDossier = idDossier;
        this.consultation = consultation;
        this.mode = mode;

        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre(getTitle()), BorderLayout.NORTH);

        // Les clés sont celles de ConsultationFormValidatorImpl.
        formulaire.ajouterLarge("dateConsultation", "Date (jj/mm/aaaa)", true, date);
        formulaire.ajouterLarge("diagnostic", "Diagnostic", false, diagnostic);
        formulaire.ajouterLarge("remarque", "Remarque", false, remarque);
        if (mode == Mode.CREATION) {
            ajouterListeActes(actController);
        }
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

        if (mode == Mode.MODIFICATION && consultation != null) {
            date.setText(consultation.dateConsultation().format(PatientController.FORMAT_DATE));
            diagnostic.setText(consultation.diagnostic() == null ? "" : consultation.diagnostic());
            remarque.setText(consultation.remarque() == null ? "" : consultation.remarque());
        } else {
            date.setText(LocalDate.now().format(PatientController.FORMAT_DATE));
        }

        setContentPane(contenu);
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    /** La consultation enregistrée, ou null si la fenêtre a été fermée sans enregistrer. */
    public ConsultationDto getResultat() {
        return resultatEnregistre;
    }

    /** Liste des actes du catalogue : Ctrl + clic pour en choisir plusieurs. */
    private void ajouterListeActes(ActController actController) {
        Resultat<List<ActDto>> catalogue = actController.lister();
        if (catalogue.succes()) {
            catalogue.valeur().forEach(modeleActes::addElement);
        } else {
            Messages.erreur(contenu, catalogue.message());
        }
        actes.setFont(Theme.police(java.awt.Font.PLAIN, 14));
        actes.setVisibleRowCount(6);
        actes.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                                   boolean s, boolean f) {
                ActDto a = (ActDto) v;
                return super.getListCellRendererComponent(l,
                        a.nom() + " (" + a.prixBase().toPlainString() + " MAD)", i, s, f);
            }
        });
        formulaire.ajouterLarge("actes", "Actes réalisés (Ctrl + clic pour plusieurs)", false,
                Theme.defilement(actes));
    }

    private void enregistrer() {
        Resultat<ConsultationDto> resultat = mode == Mode.CREATION
                ? controller.creer(idDossier, date.getText(), diagnostic.getText(), remarque.getText(),
                actes.getSelectedValuesList().stream().map(ActDto::idAct).toList())
                : controller.modifier(consultation.idConsultation(), date.getText(),
                diagnostic.getText(), remarque.getText());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            resultatEnregistre = resultat.valeur();
            dispose();
        } else if (resultat.erreurs().isEmpty()) {
            Messages.erreur(contenu, resultat.message());
        }
    }
}