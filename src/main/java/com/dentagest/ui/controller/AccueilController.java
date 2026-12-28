package com.dentagest.ui.controller;

import com.dentagest.dto.AccueilDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.AccueilService;
import com.dentagest.ui.view.AccueilPanel;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;

/** Charge la page Home hors de l'EDT et affiche le résultat. */
public class AccueilController {

    private static final Logger LOG = Logger.getLogger(AccueilController.class.getName());

    private final AccueilPanel vue;
    private final AccueilService service;
    private final String role;

    public AccueilController(AccueilPanel vue, AccueilService service, String role) {
        this.vue = vue;
        this.service = service;
        this.role = role;
        vue.setOnActualiser(this::charger);
    }

    /** Appelé à chaque affichage de la page Home. */
    public void charger() {
        vue.setChargement(true);
        new SwingWorker<AccueilDto, Void>() {
            @Override
            protected AccueilDto doInBackground() {
                return service.charger(role); // hors de l'EDT
            }

            @Override
            protected void done() { // sur l'EDT
                try {
                    vue.afficher(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    vue.afficherErreur("Chargement interrompu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    LOG.log(Level.WARNING, "Échec du chargement de la page Home", cause);
                    vue.afficherErreur(cause instanceof FinanceException
                            ? cause.getMessage()
                            : "Impossible de charger la page Home. Vérifiez la base de données.");
                } finally {
                    vue.setChargement(false);
                }
            }
        }.execute();
    }
}
