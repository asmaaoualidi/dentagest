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
import java.util.function.LongFunction;

/**
 * Export PDF des ordonnances et certificats (BF-23). Le médecin seul a le droit (PDF_ORDONNANCES_CERTIFICATS).
 * L'en-tête vient du cabinet enregistré (CabinetService.getEnTeteDocuments, BF-06).
 * Cette classe ne reçoit aucun repository, seulement une lecture du nom du médecin :
 * un export ne peut donc rien créer en base.
 */
public class DocumentsPdfService {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CabinetService cabinetService;
    private final ControleAcces controleAcces;

    private final LongFunction<String> medecinDeConsultation;

    public DocumentsPdfService(CabinetService cabinetService, ControleAcces controleAcces) {
        this(cabinetService, controleAcces, id -> null);
    }

    public DocumentsPdfService(CabinetService cabinetService, ControleAcces controleAcces,
                               LongFunction<String> medecinDeConsultation) {
        this.cabinetService = cabinetService;
        this.controleAcces = controleAcces;
        this.medecinDeConsultation = medecinDeConsultation;
    }

    public void exporterOrdonnance(File sortie, OrdonnanceDto ordonnance, String nomPatient, String nomConnecte) {
        controleAcces.verifierGestion(Droit.PDF_ORDONNANCES_CERTIFICATS);
        String nomMedecin = nomDuMedecin(ordonnance.idConsultation(), nomConnecte);
        EnTeteDocumentDto enTete = cabinetService.getEnTeteDocuments();

        Map<String, String> infos = infos(nomPatient, nomMedecin, ordonnance.dateOrdonnance());
        List<List<String>> lignes = new ArrayList<>();
        for (PrescriptionDto p : ordonnance.prescriptions()) {
            lignes.add(List.of(p.nomMedicament() == null ? "" : p.nomMedicament(),
                    String.valueOf(p.quantite()),
                    p.posologie() == null ? "" : p.posologie()));
        }
        PdfDocumentGenerator.generer(sortie, enTete, LogoPdf.png(), "ORDONNANCE", infos,
                List.of("Médicament", "Quantité", "Posologie"), lignes, null);
    }

    public void exporterCertificat(File sortie, CertificatDto certificat, String nomPatient, String nomConnecte) {
        controleAcces.verifierGestion(Droit.PDF_ORDONNANCES_CERTIFICATS);
        String nomMedecin = nomDuMedecin(certificat.idConsultation(), nomConnecte);
        EnTeteDocumentDto enTete = cabinetService.getEnTeteDocuments();

        Map<String, String> infos = infos(nomPatient, nomMedecin, certificat.dateCertificat());
        String repos = certificat.dureeRepos() > 0
                ? "nécessite un repos de " + certificat.dureeRepos() + " jour(s)"
                : "ne nécessite aucun arrêt d'activité";
        String motif = (certificat.contenu() == null || certificat.contenu().isBlank())
                ? "" : "\n\nMotif : " + certificat.contenu();
        String pied = "Je soussigné(e), Dr " + nomMedecin + ", certifie avoir examiné " + nomPatient
                + " ce jour et que son état de santé " + repos + "." + motif
                + "\n\nCertificat établi à la demande de l'intéressé(e) et remis en main propre, "
                + "pour servir et valoir ce que de droit.";
        PdfDocumentGenerator.generer(sortie, enTete, LogoPdf.png(), "CERTIFICAT MÉDICAL", infos,
                List.of(), List.of(), pied);
    }

    /** Le médecin de la consultation, pas la personne connectée qui exporte. */
    private String nomDuMedecin(Long idConsultation, String nomConnecte) {
        String nom = idConsultation == null ? null : medecinDeConsultation.apply(idConsultation);
        return nom == null ? nomConnecte : nom;
    }

    private Map<String, String> infos(String nomPatient, String nomMedecin, LocalDate date) {
        Map<String, String> infos = new LinkedHashMap<>();
        infos.put("Patient", nomPatient);
        infos.put("Médecin", nomMedecin);
        infos.put("Date", date == null ? "" : date.format(JOUR));
        return infos;
    }
}