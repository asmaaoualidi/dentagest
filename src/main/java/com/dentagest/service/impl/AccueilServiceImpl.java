package com.dentagest.service.impl;

import com.dentagest.dto.AccueilDto;
import com.dentagest.repository.api.AccueilRepo;
import com.dentagest.service.api.AccueilService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.Tx;

public class AccueilServiceImpl implements AccueilService {

    private final AccueilRepo repo;

    public AccueilServiceImpl(AccueilRepo repo) {
        this.repo = repo;
    }

    /** La page Home montre des chiffres de caisse : même droit que la consultation de la caisse. */
    @Override
    public AccueilDto charger(String role) {
        AccessControl.exiger(role, Action.CONSULTER_CAISSE);
        return Tx.execute(() -> new AccueilDto(repo.rendezVousDuJour(), repo.nombrePatients(),
                repo.dernierPatient(), repo.soldeCaisse(), repo.encaisseAujourdhui(),
                repo.resteAEncaisser(), repo.nombreFacturesNonSoldees(), repo.encaissementsSemaine(),
                repo.facturesParStatut(), repo.rendezVousSemaine()));
    }
}
