package com.dentagest.ui.consultation;

import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.ui.controller.CertificatController;
import com.dentagest.ui.controller.ConsultationController;
import com.dentagest.ui.controller.OrdonnanceController;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;

/** Ordonnances et certificats de toutes les consultations du patient. */
public class DocumentsPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ConsultationController consultations;
    private final OrdonnanceController ordonnances;
    private final CertificatController certificats;
    private final Long idDossier;
    private final String nomPatient;
    private final DefaultListModel<OrdonnanceDto> modeleOrdonnances = new DefaultListModel<>();
    private final DefaultListModel<CertificatDto> modeleCertificats = new DefaultListModel<>();
    private final JList<OrdonnanceDto> listeOrdonnances = new JList<>(modeleOrdonnances);
    private final JList<CertificatDto> listeCertificats = new JList<>(modeleCertificats);

    public DocumentsPanel(ConsultationController consultations, OrdonnanceController ordonnances,
                          CertificatController certificats, Long idDossier, String nomPatient) {
        super(new GridLayout(1, 2, 14, 0));
        this.consultations = consultations;
        this.ordonnances = ordonnances;
        this.certificats = certificats;
        this.idDossier = idDossier;
        this.nomPatient = nomPatient;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        listeOrdonnances.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                OrdonnanceDto o = (OrdonnanceDto) v;
                return super.getListCellRendererComponent(l, "Ordonnance du " + o.dateOrdonnance().format(JOUR)
                        + " - " + o.prescriptions().size() + " médicament(s)", i, s, f);
            }
        });
        listeCertificats.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                CertificatDto c = (CertificatDto) v;
                return super.getListCellRendererComponent(l, "Certificat du " + c.dateCertificat().format(JOUR)
                        + " - repos : " + c.dureeRepos() + " jour(s)", i, s, f);
            }
        });
        add(bloc("Ordonnances", listeOrdonnances, this::exporterOrdonnance));
        add(bloc("Certificats", listeCertificats, this::exporterCertificat));
    }

    public void charger() {
        modeleOrdonnances.clear();
        modeleCertificats.clear();
        Resultat<List<ConsultationDto>> liste = consultations.listerParDossier(idDossier);
        if (!liste.succes()) {
            Messages.erreur(this, liste.message());
            return;
        }
        for (ConsultationDto c : liste.valeur()) {
            Resultat<List<OrdonnanceDto>> o = ordonnances.lister(c.idConsultation());
            Resultat<List<CertificatDto>> ce = certificats.lister(c.idConsultation());
            if (!o.succes() || !ce.succes()) {
                Messages.erreur(this, o.succes() ? ce.message() : o.message());
                return;
            }
            o.valeur().forEach(modeleOrdonnances::addElement);
            ce.valeur().forEach(modeleCertificats::addElement);
        }
    }

    private JPanel bloc(String titre, JList<?> liste, Runnable action) {
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 8));
        JLabel etiquette = new JLabel(titre);
        etiquette.setFont(Theme.police(Font.BOLD, 14));
        carte.add(etiquette, BorderLayout.NORTH);
        carte.add(Theme.defilement(liste), BorderLayout.CENTER);
        BoutonArrondi bouton = new BoutonArrondi("Exporter en PDF", BoutonArrondi.Style.PRINCIPAL);
        bouton.addActionListener(e -> action.run());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(bouton);
        carte.add(bas, BorderLayout.SOUTH);
        return carte;
    }

    private void exporterOrdonnance() {
        OrdonnanceDto o = listeOrdonnances.getSelectedValue();
        if (o == null) {
            Messages.information(this, "Sélectionnez d'abord une ordonnance.");
            return;
        }
        File fichier = choisirFichier("ordonnance_" + o.idOrdonnance() + ".pdf");
        if (fichier != null) {
            afficher(ordonnances.exporterPdf(fichier, o, nomPatient));
        }
    }

    private void exporterCertificat() {
        CertificatDto c = listeCertificats.getSelectedValue();
        if (c == null) {
            Messages.information(this, "Sélectionnez d'abord un certificat.");
            return;
        }
        File fichier = choisirFichier("certificat_" + c.idCertificat() + ".pdf");
        if (fichier != null) {
            afficher(certificats.exporterPdf(fichier, c, nomPatient));
        }
    }

    private void afficher(Resultat<File> r) {
        if (r.succes()) {
            Messages.information(this, r.message());
        } else {
            Messages.erreur(this, r.message());
        }
    }

    private File choisirFichier(String nom) {
        JFileChooser choix = new JFileChooser();
        choix.setSelectedFile(new File(nom));
        if (choix.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = choix.getSelectedFile();
        return f.getName().toLowerCase().endsWith(".pdf") ? f : new File(f.getPath() + ".pdf");
    }
}