package com.dentagest.ui.controller;

import com.dentagest.domain.Facture;
import com.dentagest.dto.facture.ConsultationFacturableDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.PaiementService;
import com.dentagest.ui.view.FacturesDossierPanel;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;

/**
 * Relie le volet « Factures » du dossier médical aux services, pour UN patient (son dossier).
 * L'écran facture/paiement intégré garde son contrôleur habituel (FacturePaiementController).
 */
public class FacturesDossierController {

    private static final Logger LOG = Logger.getLogger(FacturesDossierController.class.getName());

    private record Donnees(List<Facture> factures, Map<Long, BigDecimal> restes) { }

    private final FacturesDossierPanel vue;
    private final FactureService factureService;
    private final PaiementService paiementService;
    private final String role;
    private final Long idDossier;
    private final FacturePaiementController detail;

    public FacturesDossierController(FacturesDossierPanel vue, FactureService factureService,
                                     PaiementService paiementService, String role, Long idDossier) {
        this.vue = vue;
        this.factureService = factureService;
        this.paiementService = paiementService;
        this.role = role;
        this.idDossier = idDossier;
        this.detail = new FacturePaiementController(vue.getDetail(), factureService, paiementService, role);
        detail.setApresChangement(this::charger); // facture établie ou paiement : on rafraîchit la liste
        vue.setOnSelection(detail::ouvrir);
        vue.setOnFacturer(this::facturer);
        charger();

    }

    /** Recharge la liste des factures du patient (lecture hors de l'EDT). */
    public void charger() {
        executer(() -> {
            List<Facture> factures = factureService.listerParDossier(role, idDossier);
            Map<Long, BigDecimal> restes = new HashMap<>();
            for (Facture f : factures) {
                restes.put(f.getIdFacture(), paiementService.resteAPayer(role, f.getIdFacture()));
            }
            return new Donnees(factures, restes);
        }, d -> vue.afficherFactures(d.factures(), d.restes()));
    }

    private void facturer() {
        executer(() -> factureService.consultationsAFacturer(role, idDossier), consultations -> {
            if (consultations.isEmpty()) {
                vue.message("Aucune consultation à facturer pour ce patient.", false);
                return;
            }
            Long idConsultation = vue.choisirConsultation(consultations);
            if (idConsultation != null) {
                detail.etablir(idConsultation);
            }
        });
    }

    private <T> void executer(Callable<T> tache, Consumer<T> succes) {
        vue.setChargement(true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tache.call(); // hors de l'EDT
            }

            @Override
            protected void done() { // sur l'EDT
                try {
                    succes.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    vue.message("Opération interrompue.", false);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    LOG.log(Level.WARNING, "Échec de l'opération sur les factures du dossier", cause);
                    vue.message(cause instanceof FinanceException
                            ? cause.getMessage()
                            : "La base est momentanément indisponible. Réessayez dans un instant.", false);
                } finally {
                    vue.setChargement(false);
                }
            }
        }.execute();
    }
}
