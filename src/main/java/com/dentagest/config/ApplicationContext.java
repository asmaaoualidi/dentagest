package com.dentagest.config;

import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.repository.api.ChargeRepo;
import com.dentagest.repository.api.ConsultationLectureRepo;
import com.dentagest.repository.api.DepenseRepo;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.repository.api.SituationFinanciereRepo;
import com.dentagest.repository.jdbcMySql.CaisseRepoImpl;
import com.dentagest.repository.jdbcMySql.ChargeRepoImpl;
import com.dentagest.repository.jdbcMySql.ConsultationLectureRepoImpl;
import com.dentagest.repository.jdbcMySql.DepenseRepoImpl;
import com.dentagest.repository.jdbcMySql.FactureRepoImpl;
import com.dentagest.repository.jdbcMySql.PaiementRepoImpl;
import com.dentagest.repository.jdbcMySql.SituationFinanciereRepoImpl;
import com.dentagest.service.api.CaisseService;
import com.dentagest.service.api.ChargeService;
import com.dentagest.service.api.DepenseService;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.PaiementService;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.service.impl.CaisseServiceImpl;
import com.dentagest.service.impl.ChargeServiceImpl;
import com.dentagest.service.impl.DepenseServiceImpl;
import com.dentagest.service.impl.FactureServiceImpl;
import com.dentagest.service.impl.PaiementServiceImpl;
import com.dentagest.service.impl.SituationFinanciereServiceImpl;

/** Crée une seule fois les repositories et les services, puis les fournit aux écrans. */
public final class ApplicationContext {

    private static final ApplicationContext INSTANCE = new ApplicationContext();

    private final FactureService factureService;
    private final PaiementService paiementService;
    private final SituationFinanciereService situationService;
    private final ChargeService chargeService;
    private final DepenseService depenseService;
    private final CaisseService caisseService;

    private ApplicationContext() {
        FactureRepo factureRepo = new FactureRepoImpl();
        PaiementRepo paiementRepo = new PaiementRepoImpl();
        SituationFinanciereRepo situationRepo = new SituationFinanciereRepoImpl();
        CaisseRepo caisseRepo = new CaisseRepoImpl();
        ChargeRepo chargeRepo = new ChargeRepoImpl();
        DepenseRepo depenseRepo = new DepenseRepoImpl();
        ConsultationLectureRepo consultationRepo = new ConsultationLectureRepoImpl();

        this.situationService =
                new SituationFinanciereServiceImpl(situationRepo, factureRepo, paiementRepo);
        this.factureService = new FactureServiceImpl(factureRepo, paiementRepo, situationRepo,
                consultationRepo, situationService);
        this.paiementService =
                new PaiementServiceImpl(factureRepo, paiementRepo, caisseRepo, situationService);
        this.chargeService = new ChargeServiceImpl(chargeRepo);
        this.depenseService = new DepenseServiceImpl(depenseRepo, chargeRepo, caisseRepo);
        this.caisseService = new CaisseServiceImpl(caisseRepo, paiementRepo, depenseRepo);
    }

    public static ApplicationContext getInstance() {
        return INSTANCE;
    }

    public FactureService factureService() { return factureService; }
    public PaiementService paiementService() { return paiementService; }
    public SituationFinanciereService situationService() { return situationService; }
    public ChargeService chargeService() { return chargeService; }
    public DepenseService depenseService() { return depenseService; }
    public CaisseService caisseService() { return caisseService; }
}
