package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.Facture;
import com.dentagest.util.FacturePdfExporter;
import java.io.File;

public class DemoPdf {
    public static void main(String[] args) {
        var ctx = ApplicationContext.getInstance();
        String role = "Secrétaire";
        Long idFacture = 1L;

        Facture f = ctx.factureService().trouver(role, idFacture);
        var reste = ctx.paiementService().resteAPayer(role, idFacture);
        var paiements = ctx.paiementService().historique(role, idFacture);

        File fichier = new File("facture_" + f.getNumero() + ".pdf");
        FacturePdfExporter.exporter(f, reste, paiements, fichier);
        System.out.println("PDF créé : " + fichier.getAbsolutePath());
    }
}