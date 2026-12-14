package com.dentagest.ui.consultation;

import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.ui.contrellers.CertificatController;
import com.dentagest.ui.contrellers.OrdonnanceController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;

/** Ordonnances et certificats d'une consultation, avec export PDF (BF-23). L'export ne crée aucune facture. */
public class DocumentsDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OrdonnanceController ordonnances;
    private final CertificatController certificats;
    private final String nomPatient;
    private final DefaultListModel<OrdonnanceDto> modeleOrdonnances = new DefaultListModel<>();
    private final DefaultListModel<CertificatDto> modeleCertificats = new DefaultListModel<>();
    private final JList<OrdonnanceDto> listeOrdonnances = new JList<>(modeleOrdonnances);
    private final JList<CertificatDto> listeCertificats = new JList<>(modeleCertificats);

    public DocumentsDialog(Window parent, OrdonnanceController ordonnances, CertificatController certificats,
                           Long idConsultation, String nomPatient) {
        super(parent, "Ordonnances et certificats", ModalityType.APPLICATION_MODAL);
        this.ordonnances = ordonnances;
        this.certificats = certificats;
        this.nomPatient = nomPatient;

        listeOrdonnances.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeCertificats.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeOrdonnances.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                OrdonnanceDto o = (OrdonnanceDto) v;
                return super.getListCellRendererComponent(l, "Ordonnance du " + o.dateOrdonnance().format(JOUR)
                        + " - " + o.prescriptions().size() + " médicament(s)", i, s, f);
            }
        });
        listeCertificats.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                CertificatDto c = (CertificatDto) v;
                return super.getListCellRendererComponent(l, "Certificat du " + c.dateCertificat().format(JOUR)
                        + " - repos : " + c.dureeRepos() + " jour(s)", i, s, f);
            }
        });

        Resultat<List<OrdonnanceDto>> o = ordonnances.lister(idConsultation);
        if (o.succes()) {
            o.valeur().forEach(modeleOrdonnances::addElement);
        } else {
            Messages.erreur(parent, o.message());
        }
        Resultat<List<CertificatDto>> c = certificats.lister(idConsultation);
        if (c.succes()) {
            c.valeur().forEach(modeleCertificats::addElement);
        } else {
            Messages.erreur(parent, c.message());
        }

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre("Ordonnances et certificats"), BorderLayout.NORTH);

        JPanel centre = new JPanel(new GridLayout(2, 1, 0, 14));
        centre.setOpaque(false);
        centre.add(bloc("Ordonnances", listeOrdonnances, "Exporter l'ordonnance en PDF", this::exporterOrdonnance));
        centre.add(bloc("Certificats", listeCertificats, "Exporter le certificat en PDF", this::exporterCertificat));
        contenu.add(centre, BorderLayout.CENTER);

        BoutonArrondi fermer = new BoutonArrondi("Fermer", BoutonArrondi.Style.SECONDAIRE);
        fermer.addActionListener(e -> dispose());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(fermer);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
        setSize(640, 520);
        setLocationRelativeTo(parent);
    }

    private JPanel bloc(String titre, JList<?> liste, String texteBouton, Runnable action) {
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 8));
        JLabel etiquette = new JLabel(titre);
        etiquette.setFont(Theme.police(java.awt.Font.BOLD, 14));
        carte.add(etiquette, BorderLayout.NORTH);
        carte.add(Theme.defilement(liste), BorderLayout.CENTER);
        BoutonArrondi bouton = new BoutonArrondi(texteBouton, BoutonArrondi.Style.PRINCIPAL);
        bouton.addActionListener(e -> action.run());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(bouton);
        carte.add(bas, BorderLayout.SOUTH);
        return carte;
    }

    private void exporterOrdonnance() {
        OrdonnanceDto choisie = listeOrdonnances.getSelectedValue();
        if (choisie == null) {
            Messages.information(this, "Sélectionnez d'abord une ordonnance.");
            return;
        }
        File fichier = choisirFichier("ordonnance_" + choisie.idOrdonnance() + ".pdf");
        if (fichier == null) {
            return;
        }
        Resultat<File> r = ordonnances.exporterPdf(fichier, choisie, nomPatient);
        if (r.succes()) {
            Messages.information(this, r.message());
        } else {
            Messages.erreur(this, r.message());
        }
    }

    private void exporterCertificat() {
        CertificatDto choisi = listeCertificats.getSelectedValue();
        if (choisi == null) {
            Messages.information(this, "Sélectionnez d'abord un certificat.");
            return;
        }
        File fichier = choisirFichier("certificat_" + choisi.idCertificat() + ".pdf");
        if (fichier == null) {
            return;
        }
        Resultat<File> r = certificats.exporterPdf(fichier, choisi, nomPatient);
        if (r.succes()) {
            Messages.information(this, r.message());
        } else {
            Messages.erreur(this, r.message());
        }
    }

    private File choisirFichier(String nomPropose) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(nomPropose));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File fichier = chooser.getSelectedFile();
        if (!fichier.getName().toLowerCase().endsWith(".pdf")) {
            fichier = new File(fichier.getParentFile(), fichier.getName() + ".pdf");
        }
        return fichier;
    }
}
