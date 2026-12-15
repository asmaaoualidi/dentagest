package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.DossierMedical;
import com.dentagest.domain.Sexe;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.DossierMedicalRepo;
import com.dentagest.repository.jdbcMySql.PatientRepoImpl;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.PatientService;
import com.dentagest.service.impl.PatientFormValidatorImpl;
import com.dentagest.service.impl.PatientServiceImpl;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Test manuel du module 1 AVEC la base (clic droit > Run 'DemoPatients.main()').
 * Avant : exécuter schema.sql. Le programme supprime à la fin les patients qu'il a ajoutés.
 *
 * Il affiche OK ou ECHEC pour chaque vérification :
 *   - BF-08 : un nouveau patient reçoit exactement un dossier médical ;
 *   - CA-08 : si la création du dossier échoue, le patient n'est pas enregistré ;
 *   - BNF-04 : la recherche reste rapide avec plusieurs centaines de patients.
 */
public class DemoPatients {

    /** Nombre de patients fictifs ajoutés pour le test de performance (BNF-04). */
    private static final int NB_PATIENTS = 500;
    /** Temps maximum accepté pour une recherche, en millisecondes (« moins de quelques secondes »). */
    private static final long LIMITE_MS = 2000;
    /** Préfixe des CIN fictifs, pour les retrouver et les supprimer à la fin. */
    private static final String PREFIXE_CIN = "ZZ";

    private static int echecs = 0;

    public static void main(String[] args) throws SQLException {
        ApplicationContext ctx = ApplicationContext.getInstance();
        Connection connection = ctx.getConnection();
        PatientService patients = ctx.getPatientService();
        UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE);
        supprimerPatientsDeTest(connection); // au cas où une exécution précédente se serait arrêtée

        try {
            // ---- BF-08 : patient + dossier
            int avant = compter(connection, "SELECT COUNT(*) FROM dossiermedical");
            PatientDto p = patients.creer(nouveauPatient(PREFIXE_CIN + "1", "Testeur", "Premier"));
            Long idDossier = ctx.getDossierLookup().idDossierDuPatient(p.idPatient());
            verifier("BF-08 : le nouveau patient a un dossier médical", idDossier != null);
            verifier("BF-08 : exactement un dossier de plus",
                    compter(connection, "SELECT COUNT(*) FROM dossiermedical") == avant + 1);

            // ---- CA-08 : le dossier échoue, le patient ne doit pas être enregistré
            DossierMedicalRepo dossierEnPanne = new DossierMedicalRepo() {
                @Override
                public DossierMedical save(DossierMedical dossier) {
                    throw new RepositoryException("Panne simulée du dossier médical");
                }

                @Override
                public Long findIdByPatient(Long idPatient) {
                    return null;
                }
            };
            PatientService serviceEnPanne = new PatientServiceImpl(new PatientRepoImpl(connection), dossierEnPanne,
                    new PatientFormValidatorImpl(), ctx.getControleAcces(), ctx.getTransactions());
            int patientsAvant = compter(connection, "SELECT COUNT(*) FROM patient");
            try {
                serviceEnPanne.creer(nouveauPatient(PREFIXE_CIN + "2", "Testeur", "Second"));
                verifier("CA-08 : la création doit échouer", false);
            } catch (RepositoryException attendu) {
                verifier("CA-08 : la panne du dossier est signalée", true);
            }
            verifier("CA-08 : le patient n'a pas été enregistré (rollback)",
                    compter(connection, "SELECT COUNT(*) FROM patient") == patientsAvant);

            // ---- BNF-04 : recherche sur plusieurs centaines de patients
            System.out.println("Ajout de " + NB_PATIENTS + " patients fictifs...");
            for (int i = 1; i <= NB_PATIENTS; i++) {
                patients.creer(nouveauPatient(PREFIXE_CIN + (1000 + i), "Fictif", "Patient"));
            }
            int total = compter(connection, "SELECT COUNT(*) FROM patient");
            System.out.println("Patients dans la base : " + total);
            mesurer(patients, "El Amrani", "recherche par nom");
            mesurer(patients, PREFIXE_CIN + "1250", "recherche par CIN");
            mesurer(patients, "Fictif", "recherche qui renvoie " + NB_PATIENTS + " fiches");
            mesurer(patients, "", "liste complète");
        } finally {
            supprimerPatientsDeTest(connection);
            UtilisateurCourant.fermerSession();
        }
        System.out.println(echecs == 0 ? "\nTout est OK." : "\n" + echecs + " échec(s).");
    }

    private static void mesurer(PatientService patients, String motCle, String libelle) {
        long debut = System.nanoTime();
        List<PatientDto> resultats = patients.rechercher(motCle);
        long duree = (System.nanoTime() - debut) / 1_000_000;
        verifier("BNF-04 : " + libelle + " (" + resultats.size() + " résultat(s)) en " + duree + " ms",
                duree < LIMITE_MS && !resultats.isEmpty());
    }

    private static PatientCreateRequest nouveauPatient(String cin, String nom, String prenom) {
        return new PatientCreateRequest(cin, nom, prenom, LocalDate.of(1990, 1, 1), Sexe.FEMME, null, null);
    }

    /** Supprime les dossiers puis les patients fictifs (CIN commençant par ZZ). */
    private static void supprimerPatientsDeTest(Connection connection) throws SQLException {
        String motif = PREFIXE_CIN + "%";
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM dossiermedical WHERE patient_id IN (SELECT id FROM patient WHERE cin LIKE ?)")) {
            ps.setString(1, motif);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM patient WHERE cin LIKE ?")) {
            ps.setString(1, motif);
            ps.executeUpdate();
        }
    }

    private static int compter(Connection connection, String sql) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void verifier(String nom, boolean ok) {
        System.out.println((ok ? "OK     " : "ECHEC  ") + nom);
        if (!ok) {
            echecs++;
        }
    }
}
