package com.dentagest.util;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.Facture;
import com.dentagest.domain.Paiement;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.pdf.LogoPdf;
import com.dentagest.pdf.PdfDocumentGenerator;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Export PDF d'une facture (BF-23). Ne crée ni facture ni paiement (CA-23).
 * Utilise la classe commune PdfDocumentGenerator d'Asmaa : même en-tête (cabinet de l'utilisateur connecté)
 * et même logo que les ordonnances et les certificats.
 */
public final class FacturePdfExporter {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private FacturePdfExporter() {
    }

    public static void exporter(Facture f, BigDecimal reste, List<Paiement> paiements, File fichier) {
        try {
            EnTeteDocumentDto enTete = enTeteCabinet();

            Map<String, String> infos = new LinkedHashMap<>();
            infos.put("Facture n°", f.getNumero());
            infos.put("Date", formater(f.getDateFacture()));
            infos.put("Statut", String.valueOf(f.getStatut()).replace('_', ' '));

            List<List<String>> lignes = new ArrayList<>();
            if (paiements.isEmpty()) {
                lignes.add(List.of("Aucun paiement enregistré.", "", ""));
            } else {
                for (Paiement p : paiements) {
                    lignes.add(List.of(formater(p.getDatePaiement()), p.getMontant() + " MAD",
                            String.valueOf(p.getModePaiement())));
                }
            }

            BigDecimal paye = f.getMontant().subtract(reste);
            String pied = "Montant total : " + f.getMontant() + " MAD\n"
                    + "Déjà payé : " + paye + " MAD\n"
                    + "Reste à payer : " + reste + " MAD";

            PdfDocumentGenerator.generer(fichier, enTete, LogoPdf.png(), "FACTURE", infos,
                    List.of("Date du paiement", "Montant", "Mode de paiement"), lignes, pied);
        } catch (FinanceException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new FinanceException("Export PDF impossible : " + e.getMessage(), e);
        }
    }

    /** En-tête du cabinet de l'utilisateur connecté ; sans cabinet, la facture s'imprime sans en-tête. */
    private static EnTeteDocumentDto enTeteCabinet() {
        try {
            return ApplicationContext.getInstance().getCabinetService().getEnTeteDocuments();
        } catch (RuntimeException e) {
            return null;
        }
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
