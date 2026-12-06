package com.dentagest.util;

import com.dentagest.domain.Facture;
import com.dentagest.domain.Paiement;
import com.dentagest.exceptions.FinanceException;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Export PDF d'une facture (BF-23). Ne crée ni facture ni paiement (CA-23). */
public final class FacturePdfExporter {

    private static final DeviceRgb BLEU = new DeviceRgb(0x00, 0x76, 0xA8);
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private FacturePdfExporter() {
    }

    public static void exporter(Facture f, BigDecimal reste, List<Paiement> paiements, File fichier) {
        try (PdfWriter writer = new PdfWriter(fichier);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf)) {

            // En-tête du cabinet
            doc.add(new Paragraph("DentaGest").setBold().setFontSize(22).setFontColor(BLEU));
            doc.add(new Paragraph("Cabinet dentaire").setFontSize(11));
            doc.add(new Paragraph(" "));

            // Titre et informations de la facture
            doc.add(new Paragraph("FACTURE " + f.getNumero()).setBold().setFontSize(16));
            doc.add(new Paragraph("Date : " + formater(f.getDateFacture())));
            doc.add(new Paragraph("Statut : " + f.getStatut()));
            doc.add(new Paragraph(" "));

            // Montants
            BigDecimal paye = f.getMontant().subtract(reste);
            Table resume = new Table(UnitValue.createPercentArray(new float[]{3, 2})).useAllAvailableWidth();
            ligne(resume, "Montant total", f.getMontant() + " MAD");
            ligne(resume, "Déjà payé", paye + " MAD");
            ligne(resume, "Reste à payer", reste + " MAD");
            doc.add(resume);
            doc.add(new Paragraph(" "));

            // Historique des paiements
            doc.add(new Paragraph("Historique des paiements").setBold().setFontSize(13));
            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2})).useAllAvailableWidth();
            for (String titre : new String[]{"Date", "Montant (MAD)", "Mode"}) {
                table.addHeaderCell(new Cell().add(new Paragraph(titre).setBold())
                        .setBackgroundColor(new DeviceRgb(0xE3, 0xF2, 0xFD)));
            }
            if (paiements.isEmpty()) {
                table.addCell(new Cell(1, 3).add(new Paragraph("Aucun paiement enregistré.")));
            } else {
                for (Paiement p : paiements) {
                    table.addCell(new Cell().add(new Paragraph(formater(p.getDatePaiement()))));
                    table.addCell(new Cell().add(new Paragraph(String.valueOf(p.getMontant()))
                            .setTextAlignment(TextAlignment.RIGHT)));
                    table.addCell(new Cell().add(new Paragraph(String.valueOf(p.getModePaiement()))));
                }
            }
            doc.add(table);
        } catch (Exception e) {
            throw new FinanceException("Export PDF impossible : " + e.getMessage(), e);
        }
    }

    private static void ligne(Table t, String libelle, String valeur) {
        t.addCell(new Cell().add(new Paragraph(libelle).setBold()));
        t.addCell(new Cell().add(new Paragraph(valeur).setTextAlignment(TextAlignment.RIGHT)));
    }

    private static String formater(Object date) {
        if (date instanceof LocalDateTime d) {
            return d.format(JOUR_HEURE);
        }
        if (date instanceof LocalDate d) {
            return d.format(JOUR);
        }
        return String.valueOf(date);
    }
}
