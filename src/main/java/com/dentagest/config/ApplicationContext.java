package com.dentagest.config;

import com.dentagest.repository.api.ActRepo;
import com.dentagest.repository.api.AntecedentRepo;
import com.dentagest.repository.api.CabinetRepo;
import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.repository.api.ChargeRepo;
import com.dentagest.repository.api.ConsultationLectureRepo;
import com.dentagest.repository.api.ConsultationRepo;
import com.dentagest.repository.api.CertificatRepo;
import com.dentagest.repository.api.MedicamentRepo;
import com.dentagest.repository.api.OrdonnanceRepo;
import com.dentagest.repository.api.DepenseRepo;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.repository.api.MedecinRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.repository.api.PatientAntecedentRepo;
import com.dentagest.repository.api.DossierMedicalRepo;
import com.dentagest.service.api.DossierMedicalService;
import com.dentagest.service.impl.DossierMedicalServiceImpl;
import com.dentagest.ui.controller.DossierMedicalController;
import com.dentagest.repository.api.JetonConnexionRepo;
import com.dentagest.repository.api.PatientRepo;
import com.dentagest.repository.api.RoleRepo;
import com.dentagest.repository.api.SituationFinanciereRepo;
import com.dentagest.repository.api.UserRepo;
import com.dentagest.repository.jdbcMySql.ActRepoImpl;
import com.dentagest.repository.jdbcMySql.AntecedentRepoImpl;
import com.dentagest.repository.jdbcMySql.CabinetRepoImpl;
import com.dentagest.repository.jdbcMySql.TableauDeBordRepoImpl;
import com.dentagest.repository.jdbcMySql.RendezVousLectureRepoImpl;
import com.dentagest.repository.jdbcMySql.CaisseRepoImpl;
import com.dentagest.repository.jdbcMySql.ChargeRepoImpl;
import com.dentagest.repository.jdbcMySql.ConsultationLectureRepoImpl;
import com.dentagest.repository.jdbcMySql.ConsultationRepoImpl;
import com.dentagest.repository.jdbcMySql.CertificatRepoImpl;
import com.dentagest.repository.jdbcMySql.MedicamentRepoImpl;
import com.dentagest.repository.jdbcMySql.OrdonnanceRepoImpl;
import com.dentagest.repository.jdbcMySql.DepenseRepoImpl;
import com.dentagest.repository.jdbcMySql.FactureRepoImpl;
import com.dentagest.repository.jdbcMySql.MedecinRepoImpl;
import com.dentagest.repository.jdbcMySql.PaiementRepoImpl;
import com.dentagest.repository.jdbcMySql.PatientAntecedentRepoImpl;
import com.dentagest.repository.jdbcMySql.DossierMedicalRepoImpl;
import com.dentagest.repository.jdbcMySql.JetonConnexionRepoImpl;
import com.dentagest.repository.jdbcMySql.PatientRepoImpl;
import com.dentagest.repository.jdbcMySql.RoleRepoImpl;
import com.dentagest.repository.jdbcMySql.SituationFinanciereRepoImpl;
import com.dentagest.repository.jdbcMySql.UserRepoImpl;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.ControleAccesImpl;
import com.dentagest.securite.FichierJetonLocal;
import com.dentagest.service.api.ActService;
import com.dentagest.service.api.AuthService;
import com.dentagest.service.api.AntecedentService;
import com.dentagest.service.api.CabinetService;
import com.dentagest.service.api.CaisseService;
import com.dentagest.service.api.ChargeService;
import com.dentagest.service.api.ConsultationService;
import com.dentagest.service.api.CertificatService;
import com.dentagest.service.api.DossierLookup;
import com.dentagest.service.api.MedicamentService;
import com.dentagest.service.api.OrdonnanceService;
import com.dentagest.service.api.SoinsLectureService;
import com.dentagest.service.api.DepenseService;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.PaiementService;
import com.dentagest.service.api.PasswordEncoder;
import com.dentagest.service.api.PatientService;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.service.api.UserService;
import com.dentagest.service.impl.ActFormValidatorImpl;
import com.dentagest.service.impl.ActServiceImpl;
import com.dentagest.service.impl.AuthServiceImpl;
import com.dentagest.service.impl.AntecedentFormValidatorImpl;
import com.dentagest.service.impl.AntecedentServiceImpl;
import com.dentagest.service.impl.CabinetFormValidatorImpl;
import com.dentagest.service.impl.CabinetServiceImpl;
import com.dentagest.service.impl.TableauDeBordServiceImpl;
import com.dentagest.service.impl.RendezVousLectureServiceImpl;
import com.dentagest.service.impl.CaisseServiceImpl;
import com.dentagest.service.impl.ChargeServiceImpl;
import com.dentagest.service.impl.ConsultationFormValidatorImpl;
import com.dentagest.service.impl.ConsultationServiceImpl;
import com.dentagest.service.impl.CertificatFormValidatorImpl;
import com.dentagest.service.impl.CertificatServiceImpl;
import com.dentagest.service.impl.MedicamentFormValidatorImpl;
import com.dentagest.service.impl.MedicamentServiceImpl;
import com.dentagest.service.impl.OrdonnanceFormValidatorImpl;
import com.dentagest.service.impl.OrdonnanceServiceImpl;
import com.dentagest.service.impl.SoinsLectureServiceImpl;
import com.dentagest.service.impl.DepenseServiceImpl;
import com.dentagest.service.impl.FactureServiceImpl;
import com.dentagest.service.impl.PaiementServiceImpl;
import com.dentagest.service.impl.PatientFormValidatorImpl;
import com.dentagest.service.impl.PatientServiceImpl;
import com.dentagest.service.impl.Pbkdf2PasswordEncoder;
import com.dentagest.service.impl.SituationFinanciereServiceImpl;
import com.dentagest.service.impl.UserFormValidatorImpl;
import com.dentagest.service.impl.UserServiceImpl;
import com.dentagest.service.transaction.JdbcTransactionManager;
import com.dentagest.ui.controller.ActController;
import com.dentagest.ui.controller.AntecedentController;
import com.dentagest.ui.controller.AuthController;
import com.dentagest.pdf.DocumentsPdfService;
import com.dentagest.ui.controller.CertificatController;
import com.dentagest.ui.controller.ConsultationController;
import com.dentagest.ui.controller.MedicamentController;
import com.dentagest.ui.controller.OrdonnanceController;
import com.dentagest.ui.controller.CabinetController;
import com.dentagest.ui.controller.TableauDeBordController;
import com.dentagest.ui.controller.RendezVousLectureController;
import com.dentagest.ui.controller.PatientController;
import com.dentagest.ui.controller.UtilisateurController;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Assemblage des composants (couche Configuration des consignes).
 *
 * Crée une seule fois chaque repository, service et contrôleur, et les relie entre eux.
 * Une seule connexion JDBC est partagée : c'est ce qui permet les transactions sur plusieurs tables.
 * La connexion vient de DatabaseConnection (paramètres dans application.properties).
 *
 * Section « Module 1 » : Sara (authentification, utilisateurs, cabinets, patients, antécédents).
 * Les autres membres ajoutent leurs composants à la suite.
 */
public final class ApplicationContext {

    private static ApplicationContext instance;

    private final Connection connection;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;

    // Module 1 : authentification, utilisateurs, cabinet et patients
    private final AuthService authService;
    private final AuthController authController;
    private final UserService userService;
    private final CabinetService cabinetService;
    private final PatientService patientService;
    private final UtilisateurController utilisateurController;
    private final CabinetController cabinetController;
    private final PatientController patientController;
    private final AntecedentService antecedentService;
    private final AntecedentController antecedentController;
    private final DossierMedicalService dossierMedicalService;
    private final DossierMedicalController dossierMedicalController;
    private final TableauDeBordController tableauDeBordController;
    private final RendezVousLectureController rendezVousLectureController;

    // Module 3 : soins (Asmaa)
    private final ActService actService;
    private final ConsultationService consultationService;
    private final ActController actController;
    private final ConsultationController consultationController;
    private final MedicamentService medicamentService;
    private final OrdonnanceService ordonnanceService;
    private final CertificatService certificatService;
    private final SoinsLectureService soinsLectureService;
    private final DocumentsPdfService documentsPdfService;
    private final MedicamentController medicamentController;
    private final OrdonnanceController ordonnanceController;
    private final CertificatController certificatController;
    /** Provisoire : à remplacer par le service de Mohamed quand sa table dossiermedical est publiée. */
    private final DossierLookup dossierLookup;
    // Module 4 : finances (Maryam)
    private final FactureService factureService;
    private final PaiementService paiementService;
    private final SituationFinanciereService situationService;
    private final ChargeService chargeService;
    private final DepenseService depenseService;
    private final CaisseService caisseService;

    private ApplicationContext() {
        try {
            connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException(messageConnexion(e), e);
        }
        controleAcces = new ControleAccesImpl();
        transactions = new JdbcTransactionManager(connection);

        // Repositories : tous reçoivent la même connexion.
        UserRepo userRepo = new UserRepoImpl(connection);
        RoleRepo roleRepo = new RoleRepoImpl(connection);
        MedecinRepo medecinRepo = new MedecinRepoImpl(connection);
        CabinetRepo cabinetRepo = new CabinetRepoImpl(connection);
        PatientRepo patientRepo = new PatientRepoImpl(connection);
        DossierMedicalRepo dossierMedicalRepo = new DossierMedicalRepoImpl(connection);
        AntecedentRepo antecedentRepo = new AntecedentRepoImpl(connection);
        JetonConnexionRepo jetonConnexionRepo = new JetonConnexionRepoImpl(connection);
        PatientAntecedentRepo patientAntecedentRepo = new PatientAntecedentRepoImpl(connection);

        // Services
        PasswordEncoder passwordEncoder = new Pbkdf2PasswordEncoder();
        authService = new AuthServiceImpl(userRepo, jetonConnexionRepo, passwordEncoder, new FichierJetonLocal());
        userService = new UserServiceImpl(userRepo, roleRepo, medecinRepo, cabinetRepo,
                new UserFormValidatorImpl(), passwordEncoder, controleAcces, transactions, jetonConnexionRepo);
        cabinetService = new CabinetServiceImpl(cabinetRepo, new CabinetFormValidatorImpl(), controleAcces);
        patientService = new PatientServiceImpl(patientRepo, dossierMedicalRepo, new PatientFormValidatorImpl(),
                controleAcces, transactions);
        antecedentService = new AntecedentServiceImpl(antecedentRepo, patientAntecedentRepo, patientRepo,
                new AntecedentFormValidatorImpl(), controleAcces);

        // Contrôleurs
        authController = new AuthController(authService);
        utilisateurController = new UtilisateurController(userService);
        cabinetController = new CabinetController(cabinetService);
        patientController = new PatientController(patientService);
        antecedentController = new AntecedentController(antecedentService);
        dossierMedicalService = new DossierMedicalServiceImpl(dossierMedicalRepo, userRepo, controleAcces);
        dossierMedicalController = new DossierMedicalController(dossierMedicalService);
        tableauDeBordController = new TableauDeBordController(
                new TableauDeBordServiceImpl(new TableauDeBordRepoImpl(connection), controleAcces));
        // Volet « Rendez-vous » du dossier (BF-10) : lecture seule de la table de Mohamed.
        rendezVousLectureController = new RendezVousLectureController(new RendezVousLectureServiceImpl(
                new RendezVousLectureRepoImpl(connection), dossierMedicalRepo, controleAcces));

        // ---- Module 3 : soins (Asmaa) ----
        ActRepo actRepo = new ActRepoImpl(connection);
        ConsultationRepo consultationRepo = new ConsultationRepoImpl(connection);
        actService = new ActServiceImpl(actRepo, new ActFormValidatorImpl(), controleAcces);
        consultationService = new ConsultationServiceImpl(consultationRepo, actRepo,
                new ConsultationFormValidatorImpl(), controleAcces, transactions);
        actController = new ActController(actService);
        consultationController = new ConsultationController(consultationService);

        // Sprint 3 : médicaments, ordonnances, certificats, PDF, lecture pour le dossier médical
        MedicamentRepo medicamentRepo = new MedicamentRepoImpl(connection);
        OrdonnanceRepo ordonnanceRepo = new OrdonnanceRepoImpl(connection);
        CertificatRepo certificatRepo = new CertificatRepoImpl(connection);
        medicamentService = new MedicamentServiceImpl(medicamentRepo, new MedicamentFormValidatorImpl(),
                controleAcces);
        ordonnanceService = new OrdonnanceServiceImpl(ordonnanceRepo, medicamentRepo, consultationRepo,
                new OrdonnanceFormValidatorImpl(), controleAcces, transactions);
        certificatService = new CertificatServiceImpl(certificatRepo, consultationRepo,
                new CertificatFormValidatorImpl(), controleAcces);
        soinsLectureService = new SoinsLectureServiceImpl(ordonnanceRepo, certificatRepo, controleAcces);
        documentsPdfService = new DocumentsPdfService(cabinetService, controleAcces, consultationRepo::nomMedecin);
        medicamentController = new MedicamentController(medicamentService);
        ordonnanceController = new OrdonnanceController(ordonnanceService, documentsPdfService);
        certificatController = new CertificatController(certificatService, documentsPdfService);
        // Lien patient → dossier médical, lu dans la table dossiermedical (BF-08).
        dossierLookup = dossierMedicalRepo::findIdByPatient;

        // ---- Module 4 : finances (Maryam) ----
        // Ses repositories gardent leurs constructeurs sans paramètre, comme dans sa version.
        // Son repository de lecture des consultations est renommé consultationLectureRepo
        // pour ne pas avoir le même nom de variable que consultationRepo (Module 3).
        FactureRepo factureRepo = new FactureRepoImpl();
        PaiementRepo paiementRepo = new PaiementRepoImpl();
        SituationFinanciereRepo situationRepo = new SituationFinanciereRepoImpl();
        CaisseRepo caisseRepo = new CaisseRepoImpl();
        ChargeRepo chargeRepo = new ChargeRepoImpl();
        DepenseRepo depenseRepo = new DepenseRepoImpl();
        ConsultationLectureRepo consultationLectureRepo = new ConsultationLectureRepoImpl();

        this.situationService =
                new SituationFinanciereServiceImpl(situationRepo, factureRepo, paiementRepo);
        this.factureService = new FactureServiceImpl(factureRepo, paiementRepo, situationRepo,
                consultationLectureRepo, situationService);
        this.paiementService =
                new PaiementServiceImpl(factureRepo, paiementRepo, caisseRepo, situationService);
        this.chargeService = new ChargeServiceImpl(chargeRepo);
        this.depenseService = new DepenseServiceImpl(depenseRepo, chargeRepo, caisseRepo);
        this.caisseService = new CaisseServiceImpl(caisseRepo, paiementRepo, depenseRepo);

        // Ferme la connexion quand l'application s'arrête.
        Runtime.getRuntime().addShutdownHook(new Thread(this::fermerConnexion));
    }

    /** Crée le contexte au premier appel, puis renvoie toujours le même (singleton). */
    public static synchronized ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    public ControleAcces getControleAcces() {
        return controleAcces;
    }

    public JdbcTransactionManager getTransactions() {
        return transactions;
    }

    public Connection getConnection() {
        return connection;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public AuthController getAuthController() {
        return authController;
    }

    public UserService getUserService() {
        return userService;
    }

    public CabinetService getCabinetService() {
        return cabinetService;
    }

    public PatientService getPatientService() {
        return patientService;
    }

    public UtilisateurController getUtilisateurController() {
        return utilisateurController;
    }

    public CabinetController getCabinetController() {
        return cabinetController;
    }

    public TableauDeBordController getTableauDeBordController() {
        return tableauDeBordController;
    }

    public RendezVousLectureController getRendezVousLectureController() {
        return rendezVousLectureController;
    }

    public PatientController getPatientController() {
        return patientController;
    }

    public AntecedentService getAntecedentService() {
        return antecedentService;
    }

    public DossierMedicalService getDossierMedicalService() {
        return dossierMedicalService;
    }

    public DossierMedicalController getDossierMedicalController() {
        return dossierMedicalController;
    }

    public AntecedentController getAntecedentController() {
        return antecedentController;
    }

    // ---- Module 3 : soins (Asmaa) ----

    public ActService getActService() {
        return actService;
    }

    public ConsultationService getConsultationService() {
        return consultationService;
    }

    public ActController getActController() {
        return actController;
    }

    public ConsultationController getConsultationController() {
        return consultationController;
    }

    public MedicamentService getMedicamentService() {
        return medicamentService;
    }

    public OrdonnanceService getOrdonnanceService() {
        return ordonnanceService;
    }

    public CertificatService getCertificatService() {
        return certificatService;
    }

    /** Pour Mohamed (dossier médical complet, BF-10) : ordonnances et certificats par dossier. */
    public SoinsLectureService getSoinsLectureService() {
        return soinsLectureService;
    }

    public DocumentsPdfService getDocumentsPdfService() {
        return documentsPdfService;
    }

    public MedicamentController getMedicamentController() {
        return medicamentController;
    }

    public OrdonnanceController getOrdonnanceController() {
        return ordonnanceController;
    }

    public CertificatController getCertificatController() {
        return certificatController;
    }

    public DossierLookup getDossierLookup() {
        return dossierLookup;
    }
    // ---- Module 4 : finances (Maryam) ----
    // Noms d'accesseurs de sa version, conservés pour que ses écrans compilent sans changement.

    public FactureService factureService() { return factureService; }
    public PaiementService paiementService() { return paiementService; }
    public SituationFinanciereService situationService() { return situationService; }
    public ChargeService chargeService() { return chargeService; }
    public DepenseService depenseService() { return depenseService; }
    public CaisseService caisseService() { return caisseService; }

    private void fermerConnexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Fermeture de la connexion impossible : " + e.getMessage());
        }
    }

    /** Message clair selon le code d'erreur MySQL. */
    private static String messageConnexion(SQLException e) {
        switch (e.getErrorCode()) {
            case 1049:
                return "La base « dentagest » n'existe pas. Exécutez d'abord src/main/resources/db/schema.sql.";
            case 1045:
                return "MySQL refuse l'utilisateur ou le mot de passe. Vérifiez db.user et db.password "
                        + "dans application.properties.";
            default:
                return "Connexion à MySQL impossible. Vérifiez que le serveur est démarré et que db.url est "
                        + "correcte.\nDétail : " + e.getMessage();
        }
    }
}
