package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.DossierMedical;
import com.dentagest.domain.Sexe;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.dossier.DossierMedicalDto;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.patient.PatientPageDto;
import com.dentagest.exceptions.AccesRefuseException;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.DossierMedicalRepo;
import com.dentagest.repository.jdbcMySql.PatientRepoImpl;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.DossierMedicalService;
import com.dentagest.service.api.PatientService;
import com.dentagest.service.impl.PatientFormValidatorImpl;
import com.dentagest.service.impl.PatientServiceImpl;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
    /** Cabinets des données de démonstration (schema.sql). */
    private static final Long CABINET_RABAT = 1L;
    private static final Long CABINET_SALE = 2L;

    private static int echecs = 0;

    public static void main(String[] args) throws SQLException {
        ApplicationContext ctx = ApplicationContext.getInstance();
        Connection connection = ctx.getConnection();
        PatientService patients = ctx.getPatientService();
        UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE, CABINET_RABAT);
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

                @Override
                public DossierMedical findByPatient(Long idPatient) {
                    return null;
                }

                @Override
                public void updateMedecinTraitant(Long idDossier, Long idMedecin) {
                }

                @Override
                public void updateObservations(Long idDossier, String observations) {
                }

                @Override
                public Map<Long, String> nomsMedecinsTraitants(List<Long> idsPatients) {
                    return Map.of();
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

            // ---- Pagination (comme findPage du code du professeur)
            PatientPageDto page1 = patients.listerPage(1, 10, "Fictif");
            verifier("Pagination : 10 patients sur la première page", page1.patients().size() == 10);
            verifier("Pagination : " + NB_PATIENTS + " trouvés, " + (NB_PATIENTS / 10) + " pages",
                    page1.total() == NB_PATIENTS && page1.nombrePages() == NB_PATIENTS / 10);
            verifier("Pagination : une page trop grande devient la dernière",
                    patients.listerPage(999, 10, "Fictif").page() == NB_PATIENTS / 10);

            // ---- BF-09 / CA-09 : dossier médical, médecin traitant et observations
            DossierMedicalService dossiers = ctx.getDossierMedicalService();
            DossierMedicalDto dossier = dossiers.trouverParPatient(p.idPatient());
            verifier("BF-09 : la secrétaire voit le numéro du dossier (" + dossier.numero() + ")",
                    dossier.numero().startsWith("DM-"));
            Long idMedecin = dossiers.listerMedecins().get(0).idMedecin();
            dossiers.choisirMedecinTraitant(p.idPatient(), idMedecin);
            verifier("CA-09 : la secrétaire choisit le médecin traitant",
                    idMedecin.equals(dossiers.trouverParPatient(p.idPatient()).idMedecinTraitant()));
            Long idSecretaire = premierCompte(connection, "SECRETAIRE");
            try {
                dossiers.choisirMedecinTraitant(p.idPatient(), idSecretaire);
                verifier("CA-09 : une secrétaire ne peut pas être médecin traitant", false);
            } catch (ValidationException attendu) {
                verifier("CA-09 : une secrétaire ne peut pas être médecin traitant", true);
            }
            try {
                dossiers.modifierObservations(p.idPatient(), "Essai");
                verifier("BNF-02 : la secrétaire ne modifie pas les observations", false);
            } catch (AccesRefuseException attendu) {
                verifier("BNF-02 : la secrétaire ne modifie pas les observations", true);
            }

            UtilisateurCourant.simuler("medecin.test", TypeRole.MEDECIN, CABINET_RABAT);
            dossiers.modifierObservations(p.idPatient(), "Allergie à surveiller.");
            verifier("BF-09 : le médecin enregistre les observations",
                    "Allergie à surveiller.".equals(dossiers.trouverParPatient(p.idPatient()).observations()));
            PatientDto creeParMedecin = patients.creer(nouveauPatient(PREFIXE_CIN + "3", "Testeur", "Troisieme"));
            verifier("Le médecin peut ajouter un patient (mêmes droits que la secrétaire)",
                    creeParMedecin.idPatient() != null);

            UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE, CABINET_RABAT);
            verifier("BNF-02 : la secrétaire ne voit pas les observations",
                    dossiers.trouverParPatient(p.idPatient()).observations() == null);

            // ---- Maquette E-02 : la liste affiche le médecin traitant
            String medecinAffiche = patients.trouverParId(p.idPatient()).nomMedecinTraitant();
            verifier("E-02 : la liste affiche le médecin traitant (" + medecinAffiche + ")",
                    medecinAffiche != null && medecinAffiche.startsWith("Dr "));

            // ---- Plusieurs cabinets : chaque cabinet ne voit que ses patients
            UtilisateurCourant.simuler("secretaire.sale", TypeRole.SECRETAIRE, CABINET_SALE);
            verifier("Cabinets : le cabinet de Salé ne voit pas les patients de Rabat",
                    patients.rechercher(PREFIXE_CIN).isEmpty());
            try {
                patients.trouverParId(p.idPatient());
                verifier("Cabinets : la fiche d'un patient de Rabat est refusée à Salé", false);
            } catch (ServiceException attendu) {
                verifier("Cabinets : la fiche d'un patient de Rabat est refusée à Salé", true);
            }
            try {
                dossiers.trouverParPatient(p.idPatient());
                verifier("Cabinets : le dossier d'un patient de Rabat est refusé à Salé", false);
            } catch (ServiceException attendu) {
                verifier("Cabinets : le dossier d'un patient de Rabat est refusé à Salé", true);
            }
            PatientDto patientSale = patients.creer(nouveauPatient(PREFIXE_CIN + "4", "Testeur", "Sale"));
            verifier("Cabinets : un patient créé à Salé est visible à Salé",
                    patients.rechercher(PREFIXE_CIN + "4").size() == 1);
            UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE, CABINET_RABAT);
            verifier("Cabinets : ce patient n'est pas visible à Rabat",
                    patients.rechercher(PREFIXE_CIN + "4").isEmpty() && patientSale.idPatient() != null);
        } finally {
            supprimerPatientsDeTest(connection);
            UtilisateurCourant.fermerSession();
        }
        System.out.println(echecs == 0 ? "\nTout est OK." : "\n" + echecs + " échec(s).");
    }

    /** Identifiant du premier compte du rôle donné (dans les données de démonstration). */
    private static Long premierCompte(Connection connection, String role) throws SQLException {
        String sql = "SELECT u.id FROM `user` u JOIN role r ON r.id = u.role_id WHERE r.nom = ? ORDER BY u.id LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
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
