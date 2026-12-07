package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.dto.certificat.CertificatRequest;
import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.consultation.ConsultationCreateRequest;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.dto.ordonnance.PrescriptionRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.securite.UtilisateurCourant;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Test manuel du module 3 AVEC la base (à lancer depuis IntelliJ : clic droit > Run 'DemoSoins.main()').
 * Avant : exécuter schema.sql. Le programme ajoute une consultation de test (relancer schema.sql pour nettoyer).
 *
 * Il affiche OK ou ECHEC pour chaque vérification :
 *   - 300 + 500 = 800 MAD (BF-17), prix appliqué conservé (CA-16)
 *   - ordonnance valide enregistrée, ordonnance sans ligne ou quantité 0 refusées (CA-19, CA-20)
 *   - certificat avec repos négatif refusé (CA-22)
 *   - médicament déjà prescrit : suppression refusée (RG-12)
 *   - lecture par dossier pour Mohamed
 */
public class DemoSoins {

    private static int echecs = 0;

    public static void main(String[] args) {
        ApplicationContext ctx = ApplicationContext.getInstance();

        // ---- En médecin
        UtilisateurCourant.simuler("medecin.test", TypeRole.MEDECIN);
        ConsultationDto c = ctx.getConsultationService().creer(
                new ConsultationCreateRequest(1L, 2L, LocalDate.now(), "Test DemoSoins", null));
        ctx.getConsultationService().ajouterActe(new ActeRealiseRequest(c.idConsultation(), 1L, null, null));
        ConsultationDto apres = ctx.getConsultationService()
                .ajouterActe(new ActeRealiseRequest(c.idConsultation(), 2L, "38", null));
        verifier("Total 300 + 500 = 800", apres.total().compareTo(new BigDecimal("800")) == 0);

        ConsultationDto remise = ctx.getConsultationService().ajouterActe(
                new ActeRealiseRequest(c.idConsultation(), 1L, null, new BigDecimal("250")));
        verifier("Prix appliqué saisi (250) conservé : total 1050",
                remise.total().compareTo(new BigDecimal("1050")) == 0);

        OrdonnanceDto o = ctx.getOrdonnanceService().creer(new OrdonnanceCreateRequest(c.idConsultation(),
                List.of(new PrescriptionRequest(1L, 2, "1 gélule 3 fois par jour"),
                        new PrescriptionRequest(2L, 1, "si douleur"))));
        verifier("Ordonnance enregistrée avec 2 lignes", o.prescriptions().size() == 2);

        refus("Ordonnance sans ligne refusée",
                () -> ctx.getOrdonnanceService().creer(new OrdonnanceCreateRequest(c.idConsultation(), List.of())));
        refus("Quantité 0 refusée", () -> ctx.getOrdonnanceService().creer(
                new OrdonnanceCreateRequest(c.idConsultation(), List.of(new PrescriptionRequest(1L, 0, null)))));
        refus("Repos négatif refusé", () -> ctx.getCertificatService()
                .creer(new CertificatRequest(c.idConsultation(), -1, "Repos")));
        verifier("Certificat avec repos 0 accepté", ctx.getCertificatService()
                .creer(new CertificatRequest(c.idConsultation(), 0, "Apte")).dureeRepos() == 0);

        verifier("Lecture des ordonnances du dossier 1 (pour Mohamed)",
                !ctx.getSoinsLectureService().listerOrdonnancesParDossier(1L).isEmpty());
        verifier("Lecture des certificats du dossier 1 (pour Mohamed)",
                !ctx.getSoinsLectureService().listerCertificatsParDossier(1L).isEmpty());

        // ---- En secrétaire : aucun accès au contenu clinique
        UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE);
        refus("Secrétaire : consultation refusée", () -> ctx.getConsultationService().trouverParId(c.idConsultation()));

        // ---- En administrateur : RG-12
        UtilisateurCourant.simuler("admin.test", TypeRole.ADMINISTRATEUR);
        refus("RG-12 : médicament n° 1 déjà prescrit, suppression refusée",
                () -> ctx.getMedicamentService().supprimer(1L));
        MedicamentDto neuf = ctx.getMedicamentService()
                .creer(new com.dentagest.dto.catalogue.MedicamentRequest(null, "Test-" + System.nanoTime(), null, null));
        ctx.getMedicamentService().supprimer(neuf.idMedicament());
        verifier("Médicament jamais prescrit : suppression acceptée", true);

        System.out.println(echecs == 0 ? "\nTOUT EST OK" : "\n" + echecs + " ECHEC(S)");
    }

    private static void verifier(String nom, boolean ok) {
        System.out.println((ok ? "OK     " : "ECHEC  ") + nom);
        if (!ok) {
            echecs++;
        }
    }

    private static void refus(String nom, Runnable action) {
        try {
            action.run();
            verifier(nom, false);
        } catch (ServiceException e) {
            System.out.println("OK     " + nom + "  (" + e.getMessage().replace('\n', ' ') + ")");
        }
    }
}
