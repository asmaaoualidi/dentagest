package com.dentagest.pdf;

import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.exceptions.ServiceException;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.io.File;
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
             Document doc = new Document(pdf)) {

            if (logoPng != null) {
                Image logo = new Image(ImageDataFactory.create(logoPng));
                logo.scaleToFit(180, 60);
                logo.setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.CENTER);
                logo.setMarginBottom(8);
                doc.add(logo);
            }

            if (enTete != null) {
                doc.add(new Paragraph(enTete.nom()).setBold().setFontSize(20).setFontColor(BLEU)
                        .setTextAlignment(TextAlignment.CENTER).setMarginBottom(2));
                for (String ligne : enTete.lignes()) {
                    doc.add(new Paragraph(ligne == null ? "" : ligne).setFontSize(10)
                            .setTextAlignment(TextAlignment.CENTER).setMarginTop(0).setMarginBottom(0));
                }
            }

            doc.add(new Paragraph(titre).setBold().setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER).setMarginTop(24).setMarginBottom(16));

            if (infos != null) {
                for (Map.Entry<String, String> info : infos.entrySet()) {
                    doc.add(new Paragraph(info.getKey() + " : " + info.getValue()).setMarginBottom(2));
                }
            }

            if (colonnes != null && !colonnes.isEmpty()) {
                Table table = new Table(UnitValue.createPercentArray(colonnes.size())).useAllAvailableWidth();
                table.setMarginTop(16);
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
                doc.add(new Paragraph(pied).setMarginTop(22));
            }
        } catch (Exception e) {
            throw new ServiceException("Export PDF impossible : " + e.getMessage(), e);
        }
    }
}
