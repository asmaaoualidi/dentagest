package com.dentagest.ui.utilisateur;

import com.dentagest.domain.TypeRole;
import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.utilisateur.RoleDto;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.controller.UtilisateurController;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Formulaire de création ou de modification d'un compte.
 * Les champs « Spécialité » et « N° d'ordre » n'apparaissent que si le rôle choisi est Médecin.
 */
public class UtilisateurFormDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final UtilisateurController controller;
    private final UserDto compte; // null = création
    private final Formulaire formulaire = new Formulaire();
    private final JLabel messageGlobal = Theme.erreur();

    private final JTextField nom = Theme.champ();
    private final JTextField prenom = Theme.champ();
    private final JTextField login = Theme.champ();
    private final JPasswordField motDePasse = Theme.champMotDePasse();
    private final JTextField telephone = Theme.champ();
    private final JComboBox<RoleDto> role = new JComboBox<>();
    private final JComboBox<CabinetDto> cabinet = new JComboBox<>();
    private final JTextField specialite = Theme.champ();
    private final JTextField numeroOrdre = Theme.champ();

    private boolean enregistre;

    public UtilisateurFormDialog(Window parent, UtilisateurController controller, UserDto compte) {
        super(parent, compte == null ? "Nouvel utilisateur" : "Modifier l'utilisateur", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.compte = compte;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre(compte == null ? "Nouvel utilisateur" : "Modifier « " + compte.login() + " »"));
        titres.add(Theme.sousTitre("Les champs marqués * sont obligatoires. Un compte a un seul rôle."));
        contenu.add(titres, BorderLayout.NORTH);

        Theme.styliserListe(role);
        Theme.styliserListe(cabinet);
        formulaire.ajouter("nom", "Nom", true, nom);
        formulaire.ajouter("prenom", "Prénom", true, prenom);
        formulaire.ajouter("login", "Login", true, login);
        formulaire.ajouter("motDePasse", compte == null ? "Mot de passe" : "Nouveau mot de passe (vide = inchangé)",
                compte == null, motDePasse);
        formulaire.ajouter("telephone", "Téléphone", false, telephone);
        formulaire.ajouter("role", "Rôle", true, role);
        formulaire.ajouter("cabinet", "Cabinet", true, cabinet);
        formulaire.ajouter("specialite", "Spécialité", true, specialite);
        formulaire.ajouter("numeroOrdre", "N° d'ordre", true, numeroOrdre);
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
        chargerRoles();
        chargerCabinets();
        remplir();
        role.addActionListener(e -> afficherChampsMedecin());
        afficherChampsMedecin();
        setMinimumSize(new Dimension(640, 0));
        pack();
        setLocationRelativeTo(parent);
    }

    /** Vrai si l'utilisateur a enregistré (la liste doit alors être rechargée). */
    public boolean estEnregistre() {
        return enregistre;
    }

    private void chargerRoles() {
        Resultat<List<RoleDto>> resultat = controller.listerRoles();
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
            return;
        }
        for (RoleDto r : resultat.valeur()) {
            role.addItem(r);
        }
    }

    private void chargerCabinets() {
        Resultat<List<CabinetDto>> resultat = controller.listerCabinets();
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
            return;
        }
        for (CabinetDto c : resultat.valeur()) {
            cabinet.addItem(c);
        }
    }

    private void remplir() {
        if (compte == null) {
            role.setSelectedIndex(-1);
            // S'il n'y a qu'un cabinet, il est choisi d'office.
            cabinet.setSelectedIndex(cabinet.getItemCount() == 1 ? 0 : -1);
            return;
        }
        nom.setText(compte.nom());
        prenom.setText(compte.prenom());
        login.setText(compte.login());
        telephone.setText(compte.telephone() == null ? "" : compte.telephone());
        specialite.setText(compte.specialite() == null ? "" : compte.specialite());
        numeroOrdre.setText(compte.numeroOrdre() == null ? "" : compte.numeroOrdre());
        for (int i = 0; i < role.getItemCount(); i++) {
            if (role.getItemAt(i).idRole().equals(compte.idRole())) {
                role.setSelectedIndex(i);
            }
        }
        cabinet.setSelectedIndex(-1);
        for (int i = 0; i < cabinet.getItemCount(); i++) {
            if (cabinet.getItemAt(i).idCabinet().equals(compte.idCabinet())) {
                cabinet.setSelectedIndex(i);
            }
        }
    }

    private void afficherChampsMedecin() {
        RoleDto choisi = (RoleDto) role.getSelectedItem();
        boolean medecin = choisi != null && choisi.type() == TypeRole.MEDECIN;
        // L'administrateur gère tous les cabinets : pas de champ Cabinet pour lui.
        formulaire.afficherChamp("cabinet", !estAdministrateur(choisi));
        formulaire.afficherChamp("specialite", medecin);
        formulaire.afficherChamp("numeroOrdre", medecin);
        pack();
    }

    private static boolean estAdministrateur(RoleDto choisi) {
        return choisi != null && choisi.type() == TypeRole.ADMINISTRATEUR;
    }

    private void enregistrer() {
        RoleDto choisi = (RoleDto) role.getSelectedItem();
        Long idRole = choisi == null ? null : choisi.idRole();
        CabinetDto cabinetChoisi = (CabinetDto) cabinet.getSelectedItem();
        Long idCabinet = cabinetChoisi == null || estAdministrateur(choisi) ? null : cabinetChoisi.idCabinet();
        String mdp = new String(motDePasse.getPassword());

        Resultat<UserDto> resultat;
        if (compte == null) {
            resultat = controller.creer(new UserCreateRequest(nom.getText(), prenom.getText(), login.getText(),
                    mdp, telephone.getText(), idRole, idCabinet, specialite.getText(), numeroOrdre.getText()));
        } else {
            resultat = controller.modifier(new UserUpdateRequest(compte.idUser(), nom.getText(), prenom.getText(),
                    login.getText(), mdp, telephone.getText(), idRole, idCabinet, specialite.getText(),
                    numeroOrdre.getText()));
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
