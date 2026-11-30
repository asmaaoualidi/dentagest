package com.dentagest.ui.cabinet;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.ui.contrellers.CabinetController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Écran « Cabinet » de l'administrateur (BF-05).
 * À droite, un aperçu de l'en-tête qui sera imprimé sur les factures, ordonnances et certificats (BF-06).
 */
public class CabinetView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final CabinetController controller;
    private final Formulaire formulaire = new Formulaire();
    private final JTextField nom = Theme.champ();
    private final JTextField adresse = Theme.champ();
    private final JTextField telephone = Theme.champ();
    private final JTextField email = Theme.champ();
    private final JTextField ice = Theme.champ();
    private final JPanel apercu = new JPanel();

    public CabinetView(CabinetController controller) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Cabinet"));
        titres.add(Theme.sousTitre("Informations du cabinet, reprises dans l'en-tête de chaque document PDF"));
        add(titres, BorderLayout.NORTH);

        JPanel colonnes = new JPanel(new GridLayout(1, 2, 20, 0));
        colonnes.setOpaque(false);
        colonnes.add(creerCarteFormulaire());
        colonnes.add(creerCarteApercu());
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(colonnes, BorderLayout.NORTH);
        add(haut, BorderLayout.CENTER);

        charger();
    }

    private JPanel creerCarteFormulaire() {
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 12));
        JLabel titre = new JLabel("Informations du cabinet");
        titre.setFont(Theme.police(Font.BOLD, 16));
        titre.setForeground(Theme.TEXTE);
        carte.add(titre, BorderLayout.NORTH);

        formulaire.ajouterLarge("nom", "Nom du cabinet", true, nom);
        formulaire.ajouterLarge("adresse", "Adresse", true, adresse);
        formulaire.ajouter("telephone", "Téléphone", true, telephone);
        formulaire.ajouter("email", "Email", false, email);
        formulaire.ajouterLarge("ice", "ICE (Identifiant Commun de l'Entreprise, 15 chiffres)", true, ice);
        carte.add(formulaire, BorderLayout.CENTER);

        BoutonArrondi enregistrer = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
        enregistrer.addActionListener(e -> enregistrer());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(enregistrer);
        carte.add(bas, BorderLayout.SOUTH);
        return carte;
    }

    private JPanel creerCarteApercu() {
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 12));
        JLabel titre = new JLabel("Aperçu de l'en-tête des documents");
        titre.setFont(Theme.police(Font.BOLD, 16));
        titre.setForeground(Theme.TEXTE);
        carte.add(titre, BorderLayout.NORTH);

        // Imitation d'une page PDF : fond blanc, logo, nom en bleu, coordonnées, filet bleu.
        apercu.setLayout(new BorderLayout(14, 0));
        apercu.setBackground(Color.WHITE);
        apercu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 3, 1, Theme.BLEU),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(apercu, BorderLayout.NORTH);
        carte.add(haut, BorderLayout.CENTER);

        JLabel note = Theme.sousTitre("<html>Utilisé par les PDF des factures (Maryam), ordonnances et "
                + "certificats (Asmaa).</html>");
        carte.add(note, BorderLayout.SOUTH);
        return carte;
    }

    private void charger() {
        Resultat<CabinetDto> resultat = controller.charger();
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
            return;
        }
        CabinetDto cabinet = resultat.valeur();
        if (cabinet != null) {
            nom.setText(cabinet.nom());
            adresse.setText(cabinet.adresse());
            telephone.setText(cabinet.telephone());
            email.setText(cabinet.email() == null ? "" : cabinet.email());
            ice.setText(cabinet.ice());
        }
        actualiserApercu();
    }

    private void enregistrer() {
        Resultat<CabinetDto> resultat = controller.enregistrer(new CabinetRequest(
                nom.getText(), adresse.getText(), telephone.getText(), email.getText(), ice.getText()));
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            Messages.information(this, resultat.message());
            actualiserApercu();
        } else if (resultat.erreurs().isEmpty()) {
            Messages.erreur(this, resultat.message());
        }
    }

    /** L'aperçu est construit avec la même méthode que les PDF : getEnTeteDocuments() (BF-06). */
    private void actualiserApercu() {
        apercu.removeAll();
        Resultat<EnTeteDocumentDto> resultat = controller.enTeteDocuments();
        if (!resultat.succes()) {
            apercu.add(Theme.sousTitre(resultat.message()), BorderLayout.CENTER);
        } else {
            EnTeteDocumentDto entete = resultat.valeur();
            JPanel colonneLogo = new JPanel(new BorderLayout());
            colonneLogo.setOpaque(false);
            colonneLogo.add(new JLabel(LogoDentaGest.icone(52)), BorderLayout.NORTH);
            apercu.add(colonneLogo, BorderLayout.WEST);
            JPanel lignes = new JPanel();
            lignes.setLayout(new BoxLayout(lignes, BoxLayout.Y_AXIS));
            lignes.setOpaque(false);
            JLabel nomCabinet = new JLabel(entete.nom());
            nomCabinet.setFont(Theme.police(Font.BOLD, 18));
            nomCabinet.setForeground(Theme.BLEU);
            lignes.add(nomCabinet);
            for (String ligne : entete.lignes()) {
                JLabel label = new JLabel(ligne);
                label.setFont(Theme.police(Font.PLAIN, 13));
                label.setForeground(Theme.TEXTE);
                lignes.add(label);
            }
            apercu.add(lignes, BorderLayout.CENTER);
        }
        apercu.revalidate();
        apercu.repaint();
    }
}
