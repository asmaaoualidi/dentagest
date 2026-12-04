package com.dentagest.ui.controller;

import com.dentagest.dto.SituationDetailDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.ui.view.SituationFinancierePanel;
import javax.swing.SwingWorker;

/** Fait le lien entre l'écran Situation financière et le service. */
public class SituationFinanciereController {

    private final SituationFinancierePanel vue;
    private final SituationFinanciereService service;
    private final String role;

    public SituationFinanciereController(SituationFinancierePanel vue,
                                         SituationFinanciereService service, String role) {
        this.vue = vue;
        this.service = service;
        this.role = role;
        vue.setOnConsulter(this::consulter);
    }

    private void consulter() {
        Long idDossier;
        try {
            idDossier = Long.parseLong(vue.getDossierTexte());
            if (idDossier <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            vue.message("Le numéro de dossier doit être un nombre entier positif (exemple : 1).", false);
            return;
        }

        vue.setChargement(true);
        vue.message(" ", true);

        new SwingWorker<SituationDetailDto, Void>() {
            @Override
            protected SituationDetailDto doInBackground() {
                return service.consulter(role, idDossier);
            }

            @Override
            protected void done() {
                vue.setChargement(false);
                try {
                    SituationDetailDto d = get();
                    vue.afficher(d);
                    if (d.getSituation() == null) {
                        vue.message("Aucune situation financière pour ce dossier (pas encore de facture).", false);
                    } else {
                        vue.message("Situation chargée.", true);
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    vue.message(cause instanceof FinanceException
                            ? cause.getMessage()
                            : "Erreur inattendue : " + cause.getMessage(), false);
                }
            }
        }.execute();
    }
}
