package com.dentagest.ui.session;

import com.dentagest.domain.TypeRole;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.contrellers.UtilisateurController;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

/**
 * Fenêtre « Session » : choix du compte qui utilise l'application.
 * L'authentification (BF-01, maquette E-01) est exclue du plan : on choisit directement
 * un compte actif, et UtilisateurCourant reçoit son login et son rôle.
 * Les comptes désactivés n'apparaissent pas (CA-02).
 */
public class ChoixProfilDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final UtilisateurController controller;
    private final DefaultListModel<UserDto> comptes = new DefaultListModel<>();
    private final JList<UserDto> liste = new JList<>(comptes);
    private boolean sessionOuverte;

    public ChoixProfilDialog(UtilisateurController controller) {
        super((java.awt.Frame) null, "DentaGest — Session", true);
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
        bandeau.add(javax.swing.Box.createVerticalStrut(14));
        bandeau.add(slogan);
        contenu.add(bandeau, BorderLayout.WEST);

        // Partie droite : explication + liste des comptes
        JPanel droite = new JPanel(new BorderLayout(0, 14));
        droite.setOpaque(false);
        droite.setBorder(BorderFactory.createEmptyBorder(30, 30, 24, 30));
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Session"));
        droite.add(titres, BorderLayout.NORTH);

        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setCellRenderer(new RenduCompte());
        liste.setFixedCellHeight(58);
        liste.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ouvrir();
                }
            }
        });
        droite.add(Theme.defilement(liste), BorderLayout.CENTER);

        BoutonArrondi ouvrir = new BoutonArrondi("Ouvrir la session", BoutonArrondi.Style.PRINCIPAL);
        ouvrir.addActionListener(e -> ouvrir());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(ouvrir);
        droite.add(bas, BorderLayout.SOUTH);
        contenu.add(droite, BorderLayout.CENTER);

        setContentPane(contenu);
        getRootPane().setDefaultButton(ouvrir);
        charger();
        setSize(780, 470);
        setLocationRelativeTo(null);
    }

    /** Vrai si un compte a été choisi (sinon l'application se ferme). */
    public boolean estSessionOuverte() {
        return sessionOuverte;
    }

    private void charger() {
        Resultat<List<UserDto>> resultat = controller.listerComptesActifs();
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
            return;
        }
        for (UserDto compte : resultat.valeur()) {
            comptes.addElement(compte);
        }
        if (!comptes.isEmpty()) {
            liste.setSelectedIndex(0);
        }
    }

    private void ouvrir() {
        UserDto compte = liste.getSelectedValue();
        if (compte == null) {
            Messages.information(this, "Choisissez un compte dans la liste.");
            return;
        }
        controller.ouvrirSession(compte);
        sessionOuverte = true;
        dispose();
    }

    /** Une ligne de la liste : nom complet, puis rôle et login. */
    private static class RenduCompte implements ListCellRenderer<UserDto> {
        @Override
        public Component getListCellRendererComponent(JList<? extends UserDto> list, UserDto compte, int index,
                                                      boolean selection, boolean focus) {
            JPanel ligne = new JPanel(new GridLayout(2, 1));
            ligne.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDURE),
                    BorderFactory.createEmptyBorder(6, 14, 6, 14)));
            ligne.setBackground(selection ? Theme.BLEU_CLAIR : Theme.CARTE);
            JLabel nom = new JLabel(compte.nomComplet());
            nom.setFont(Theme.police(Font.BOLD, 14));
            nom.setForeground(Theme.TEXTE);
            String role = compte.role() == TypeRole.MEDECIN
                    ? "Médecin • " + compte.specialite()
                    : compte.role().getLibelle();
            String cabinet = compte.nomCabinet() == null ? "" : "  —  " + compte.nomCabinet();
            JLabel detail = new JLabel(role + "  —  " + compte.login() + cabinet);
            detail.setFont(Theme.police(Font.PLAIN, 12));
            detail.setForeground(Theme.BLEU);
            ligne.add(nom);
            ligne.add(detail);
            return ligne;
        }
    }
}
