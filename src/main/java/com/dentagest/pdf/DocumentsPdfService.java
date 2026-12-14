package com.dentagest.pdf;

import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.dto.ordonnance.PrescriptionDto;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.CabinetService;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Export PDF des ordonnances et certificats (BF-23). Le médecin seul a le droit (PDF_ORDONNANCES_CERTIFICATS).
 * L'en-tête vient du cabinet enregistré (CabinetService.getEnTeteDocuments, BF-06).
 * Cette classe ne reçoit aucun repository : un export ne peut donc rien créer en base.
 */
public class DocumentsPdfService {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CabinetService cabinetService;
    private final ControleAcces controleAcces;

    public DocumentsPdfService(CabinetService cabinetService, ControleAcces controleAcces) {
        this.cabinetService = cabinetService;
        this.controleAcces = controleAcces;
    }

    public void exporterOrdonnance(File sortie, OrdonnanceDto ordonnance, String nomPatient, String nomMedecin) {
        controleAcces.verifierGestion(Droit.PDF_ORDONNANCES_CERTIFICATS);
        EnTeteDocumentDto enTete = cabinetService.getEnTeteDocuments();

        Map<String, String> infos = infos(nomPatient, nomMedecin, ordonnance.dateOrdonnance());
        List<List<String>> lignes = new ArrayList<>();
        for (PrescriptionDto p : ordonnance.prescriptions()) {
            lignes.add(List.of(p.nomMedicament() == null ? "" : p.nomMedicament(),
                    String.valueOf(p.quantite()),
                    p.posologie() == null ? "" : p.posologie()));
        }
        PdfDocumentGenerator.generer(sortie, enTete, "ORDONNANCE", infos,
                List.of("Médicament", "Quantité", "Posologie"), lignes, null);
    }

    public void exporterCertificat(File sortie, CertificatDto certificat, String nomPatient, String nomMedecin) {
        controleAcces.verifierGestion(Droit.PDF_ORDONNANCES_CERTIFICATS);
        EnTeteDocumentDto enTete = cabinetService.getEnTeteDocuments();

        Map<String, String> infos = infos(nomPatient, nomMedecin, certificat.dateCertificat());
        String pied = (certificat.contenu() == null ? "" : certificat.contenu())
                + "\n\nDurée de repos : " + certificat.dureeRepos() + " jour(s).";
        PdfDocumentGenerator.generer(sortie, enTete, "CERTIFICAT MÉDICAL", infos,
                List.of(), List.of(), pied);
    }

    private Map<String, String> infos(String nomPatient, String nomMedecin, LocalDate date) {
        Map<String, String> infos = new LinkedHashMap<>();
        infos.put("Patient", nomPatient);
        infos.put("Médecin", nomMedecin);
        infos.put("Date", date == null ? "" : date.format(JOUR));
        return infos;
    }
}
