package com.dentagest.config;

import com.dentagest.repository.api.ActRepo;
import com.dentagest.repository.api.AntecedentRepo;
import com.dentagest.repository.api.CabinetRepo;
import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.repository.api.ChargeRepo;
import com.dentagest.repository.api.ConsultationLectureRepo;
import com.dentagest.repository.api.ConsultationRepo;
import com.dentagest.repository.api.DepenseRepo;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.repository.api.MedecinRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.repository.api.PatientAntecedentRepo;
import com.dentagest.repository.api.PatientRepo;
import com.dentagest.repository.api.RoleRepo;
import com.dentagest.repository.api.SituationFinanciereRepo;
import com.dentagest.repository.api.UserRepo;
import com.dentagest.repository.jdbcMySql.ActRepoImpl;
import com.dentagest.repository.jdbcMySql.AntecedentRepoImpl;
import com.dentagest.repository.jdbcMySql.CabinetRepoImpl;
import com.dentagest.repository.jdbcMySql.CaisseRepoImpl;
import com.dentagest.repository.jdbcMySql.ChargeRepoImpl;
import com.dentagest.repository.jdbcMySql.ConsultationLectureRepoImpl;
import com.dentagest.repository.jdbcMySql.ConsultationRepoImpl;
import com.dentagest.repository.jdbcMySql.DepenseRepoImpl;
import com.dentagest.repository.jdbcMySql.FactureRepoImpl;
import com.dentagest.repository.jdbcMySql.MedecinRepoImpl;
import com.dentagest.repository.jdbcMySql.PaiementRepoImpl;
import com.dentagest.repository.jdbcMySql.PatientAntecedentRepoImpl;
import com.dentagest.repository.jdbcMySql.PatientRepoImpl;
import com.dentagest.repository.jdbcMySql.RoleRepoImpl;
import com.dentagest.repository.jdbcMySql.SituationFinanciereRepoImpl;
import com.dentagest.repository.jdbcMySql.UserRepoImpl;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.ControleAccesImpl;
import com.dentagest.service.api.ActService;
import com.dentagest.service.api.AntecedentService;
import com.dentagest.service.api.CabinetService;
import com.dentagest.service.api.CaisseService;
import com.dentagest.service.api.ChargeService;
import com.dentagest.service.api.ConsultationService;
import com.dentagest.service.api.DepenseService;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.PaiementService;
import com.dentagest.service.api.PasswordEncoder;
import com.dentagest.service.api.PatientService;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.service.api.UserService;
import com.dentagest.service.impl.ActFormValidatorImpl;
import com.dentagest.service.impl.ActServiceImpl;
import com.dentagest.service.impl.AntecedentFormValidatorImpl;
import com.dentagest.service.impl.AntecedentServiceImpl;
import com.dentagest.service.impl.CabinetFormValidatorImpl;
import com.dentagest.service.impl.CabinetServiceImpl;
import com.dentagest.service.impl.CaisseServiceImpl;
import com.dentagest.service.impl.ChargeServiceImpl;
import com.dentagest.service.impl.ConsultationFormValidatorImpl;
import com.dentagest.service.impl.ConsultationServiceImpl;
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
import com.dentagest.ui.contrellers.ActController;
import com.dentagest.ui.contrellers.AntecedentController;
import com.dentagest.ui.contrellers.CabinetController;
import com.dentagest.ui.contrellers.PatientController;
import com.dentagest.ui.contrellers.UtilisateurController;
import java.sql.Connection;
import java.sql.SQLException;
import com.dentagest.config.DatabaseConnection;

/**
 * Assemblage des composants (couche Configuration des consignes).
 *
 * Crée une seule fois chaque repository, service et contrôleur, et les relie entre eux.
 * Une seule connexion JDBC est partagée : c'est ce qui permet les transactions sur plusieurs tables.
 * La connexion vient de DatabaseConnection (paramètres dans application.properties).
 *
 * Section « Module 1 » : Sara (utilisateurs, cabinets, patients, antécédents).
 * Les autres membres ajoutent leurs composants à la suite.
 */
public final class ApplicationContext {

    private static ApplicationContext instance;

    private final Connection connection;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;

    // Module 1 : utilisateurs, cabinet et patients
    private final UserService userService;
    private final CabinetService cabinetService;
    private final PatientService patientService;
    private final UtilisateurController utilisateurController;
    private final CabinetController cabinetController;
    private final PatientController patientController;
    private final AntecedentService antecedentService;
    private final AntecedentController antecedentController;

    // Module 3 : soins (Asmaa)
    private final ActService actService;
    private final ConsultationService consultationService;
    private final ActController actController;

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
        AntecedentRepo antecedentRepo = new AntecedentRepoImpl(connection);
        PatientAntecedentRepo patientAntecedentRepo = new PatientAntecedentRepoImpl(connection);

        // Services
        PasswordEncoder passwordEncoder = new Pbkdf2PasswordEncoder();
        userService = new UserServiceImpl(userRepo, roleRepo, medecinRepo, cabinetRepo,
                new UserFormValidatorImpl(), passwordEncoder, controleAcces, transactions);
        cabinetService = new CabinetServiceImpl(cabinetRepo, new CabinetFormValidatorImpl(), controleAcces);
        patientService = new PatientServiceImpl(patientRepo, new PatientFormValidatorImpl(),
                controleAcces, transactions);
        antecedentService = new AntecedentServiceImpl(antecedentRepo, patientAntecedentRepo, patientRepo,
                new AntecedentFormValidatorImpl(), controleAcces);

        // Contrôleurs
        utilisateurController = new UtilisateurController(userService);
        cabinetController = new CabinetController(cabinetService);
        patientController = new PatientController(patientService);
        antecedentController = new AntecedentController(antecedentService);

        // ---- Module 3 : soins (Asmaa) ----
        ActRepo actRepo = new ActRepoImpl(connection);
        ConsultationRepo consultationRepo = new ConsultationRepoImpl(connection);
        actService = new ActServiceImpl(actRepo, new ActFormValidatorImpl(), controleAcces);
        consultationService = new ConsultationServiceImpl(consultationRepo, actRepo,
                new ConsultationFormValidatorImpl(), controleAcces, transactions);
        actController = new ActController(actService);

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

    public PatientController getPatientController() {
        return patientController;
    }

    public AntecedentService getAntecedentService() {
        return antecedentService;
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