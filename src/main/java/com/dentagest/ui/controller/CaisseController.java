package com.dentagest.ui.controller;

import com.dentagest.dto.ResumeCaisseDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.CaisseService;
import com.dentagest.ui.view.CaissePanel;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;

/** Relie la vue au service. L'appel à la base se fait hors de l'EDT (SwingWorker). */
public class CaisseController {

    private static final Logger LOG = Logger.getLogger(CaisseController.class.getName());

    private final CaissePanel vue;
    private final CaisseService service;
    private final String role;

    public CaisseController(CaissePanel vue, CaisseService service, String role) {
        this.vue = vue;
        this.service = service;
        this.role = role;
        this.vue.setOnActualiser(this::charger);
    }

    public void charger() {
        vue.setChargement(true);
        new SwingWorker<ResumeCaisseDto, Void>() {
            @Override
            protected ResumeCaisseDto doInBackground() {
                return service.consulter(role); // thread séparé : la fenêtre ne se bloque pas
            }

            @Override
            protected void done() { // exécuté sur l'EDT
                try {
                    vue.afficher(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    vue.afficherErreur("Chargement interrompu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    LOG.log(Level.WARNING, "Échec du chargement de la caisse", cause);
                    vue.afficherErreur(cause instanceof FinanceException
                            ? cause.getMessage()
                            : "La base est momentanément indisponible. Cliquez sur Actualiser pour réessayer.");
                } finally {
                    vue.setChargement(false);
                }
            }
        }.execute();
    }
}
