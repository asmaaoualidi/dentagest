package com.dentagest.pdf;

import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.exceptions.ServiceException;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Classe commune de génération de PDF (BF-23, CA-23) : en-tête du cabinet, titre, informations,
 * tableau facultatif et texte de fin. Elle n'accède jamais à la base : un export ne crée rien.
 *
 * Utilisée pour les ordonnances et certificats (Asmaa) ; Maryam peut l'utiliser pour les factures
 * afin d'avoir le même en-tête (EnTeteDocumentDto vient de CabinetService.getEnTeteDocuments()).
 */
public final class PdfDocumentGenerator {

    private static final DeviceRgb BLEU = new DeviceRgb(0x00, 0x76, 0xA8);
    private static final DeviceRgb BLEU_CLAIR = new DeviceRgb(0xCF, 0xE8, 0xF7);

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private PdfDocumentGenerator() {
    }

    /**
     * @param sortie   fichier PDF à créer
     * @param enTete   en-tête du cabinet (nom, adresse, téléphone, ICE)
     * @param titre    titre du document (ex. « ORDONNANCE »)
     * @param infos    lignes « libellé : valeur » (patient, médecin, date...), dans l'ordre
     * @param colonnes titres du tableau (liste vide ou null : pas de tableau)
     * @param lignes   lignes du tableau
     * @param pied     texte final (peut être null)
     */
    public static void generer(File sortie, EnTeteDocumentDto enTete, String titre, Map<String, String> infos,
                               List<String> colonnes, List<List<String>> lignes, String pied) {
        generer(sortie, enTete, null, titre, infos, colonnes, lignes, pied);
    }

    /**
     * Même chose, avec le logo du cabinet en haut de la page.
     *
     * @param logoPng octets d'une image PNG (par exemple LogoPdf.png()) ; null : pas de logo
     */
    public static void generer(File sortie, EnTeteDocumentDto enTete, byte[] logoPng, String titre,
                               Map<String, String> infos, List<String> colonnes, List<List<String>> lignes,
                               String pied) {
        try (PdfWriter writer = new PdfWriter(sortie);
             PdfDocument pdf = new PdfDocument(writer);
             // false : les pages restent ouvertes, pour ajouter le pied de page à la fin.
             Document doc = new Document(pdf, PageSize.A4, false)) {

            // Grande marge en bas : la place du pied de page.
            doc.setMargins(40, 56, 110, 56);

            ajouterEnTete(doc, enTete, logoPng);

            doc.add(new Paragraph(titre).setBold().setFontSize(16).setFontColor(BLEU)
                    .setTextAlignment(TextAlignment.CENTER).setMarginTop(60).setMarginBottom(28));

            if (infos != null) {
                for (Map.Entry<String, String> info : infos.entrySet()) {
                    doc.add(new Paragraph()
                            .add(new Text(info.getKey() + " : ").setBold())
                            .add(new Text(String.valueOf(info.getValue())))
                            .setFontSize(10).setMarginBottom(4));
                }
            }

            if (colonnes != null && !colonnes.isEmpty()) {
                Table table = new Table(UnitValue.createPercentArray(colonnes.size())).useAllAvailableWidth();
                table.setMarginTop(16).setFontSize(10);
                for (String colonne : colonnes) {
                    table.addHeaderCell(new Cell().add(new Paragraph(colonne).setBold())
                            .setBackgroundColor(BLEU_CLAIR));
                }
                for (List<String> ligne : lignes) {
                    for (String valeur : ligne) {
                        table.addCell(new Cell().add(new Paragraph(valeur == null ? "" : valeur)));
                    }
                }
                doc.add(table);
            }

            if (pied != null && !pied.isBlank()) {
                doc.add(new Paragraph(pied).setFontSize(10).setMarginTop(22));
            }

            // Signature : seulement pour les documents du médecin, pas pour les factures.
            if (titre.startsWith("CERTIFICAT") || titre.startsWith("ORDONNANCE")) {
                ajouterSignature(doc);
            }

            ajouterPiedDePage(pdf, doc, enTete);
        } catch (Exception e) {
            throw new ServiceException("Export PDF impossible : " + e.getMessage(), e);
        }
    }

    /** Nom du cabinet à gauche, logo à droite. */
    private static void ajouterEnTete(Document doc, EnTeteDocumentDto enTete, byte[] logoPng) {
        Table haut = new Table(UnitValue.createPercentArray(new float[]{60, 40})).useAllAvailableWidth();

        // « DentaGest » est déjà écrit dans le logo : on ne le répète pas dans le nom.
        String nom = enTete == null ? "" : enTete.nom().replace("DentaGest", "").trim();
        haut.addCell(new Cell().add(new Paragraph(nom).setBold().setFontSize(18).setFontColor(BLEU))
                .setBorder(Border.NO_BORDER).setVerticalAlignment(VerticalAlignment.MIDDLE));

        Cell droite = new Cell().setBorder(Border.NO_BORDER).setVerticalAlignment(VerticalAlignment.MIDDLE);
        if (logoPng != null) {
            Image logo = new Image(ImageDataFactory.create(logoPng));
            logo.scaleToFit(140, 48);
            logo.setHorizontalAlignment(HorizontalAlignment.RIGHT);
            droite.add(logo);
        }
        haut.addCell(droite);
        doc.add(haut);
    }

    private static void ajouterSignature(Document doc) {
        doc.add(new Paragraph("Fait le " + LocalDate.now().format(JOUR)).setFontSize(9)
                .setTextAlignment(TextAlignment.RIGHT).setMarginTop(30).setMarginBottom(2));
        doc.add(new Paragraph("Signature et cachet du médecin").setItalic().setFontSize(9)
                .setTextAlignment(TextAlignment.RIGHT).setMarginTop(0));
    }

    /** Sur chaque page : ligne bleue, coordonnées du cabinet et numéro de page. */
    private static void ajouterPiedDePage(PdfDocument pdf, Document doc, EnTeteDocumentDto enTete) {
        int total = pdf.getNumberOfPages();
        for (int page = 1; page <= total; page++) {
            float largeur = pdf.getPage(page).getPageSize().getWidth();
            float centre = largeur / 2;

            new PdfCanvas(pdf.getPage(page))
                    .setStrokeColor(BLEU).setLineWidth(1.5f)
                    .moveTo(30, 100).lineTo(largeur - 30, 100).stroke();

            if (enTete != null) {
                float y = 82;
                for (String ligne : enTete.lignes()) {
                    doc.showTextAligned(new Paragraph(ligne == null ? "" : ligne).setFontSize(10),
                            centre, y, page, TextAlignment.CENTER, VerticalAlignment.BOTTOM, 0);
                    y -= 15;
                }
            }
            doc.showTextAligned(new Paragraph(page + " / " + total).setFontSize(8).setFontColor(BLEU),
                    centre, 24, page, TextAlignment.CENTER, VerticalAlignment.BOTTOM, 0);
        }
    }
}