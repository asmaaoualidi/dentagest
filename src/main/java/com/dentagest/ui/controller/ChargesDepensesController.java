package com.dentagest.ui.controller;

import com.dentagest.domain.Charge;
import com.dentagest.domain.Depense;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.ChargeService;
import com.dentagest.service.api.DepenseService;
import com.dentagest.ui.view.ChargesDepensesPanel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;

/** Relie la vue aux services. Les appels à la base se font hors de l'EDT (SwingWorker). */
public class ChargesDepensesController {

    private static final Logger LOG = Logger.getLogger(ChargesDepensesController.class.getName());
    private static final Long ID_CABINET = 1L; // un seul cabinet en V1.0

    private record Donnees(List<Charge> charges, List<Depense> depenses) { }

    private final ChargesDepensesPanel vue;
    private final ChargeService chargeService;
    private final DepenseService depenseService;
    private final String role;

    public ChargesDepensesController(ChargesDepensesPanel vue, ChargeService chargeService,
                                     DepenseService depenseService, String role) {
        this.vue = vue;
        this.chargeService = chargeService;
        this.depenseService = depenseService;
        this.role = role;
        vue.setOnCreerCharge(this::creerCharge);
        vue.setOnEnregistrerDepense(this::enregistrerDepense);
    }

    public void charger() {
        executer(this::lireTout, d -> vue.afficher(d.charges(), d.depenses()));
    }

    private void creerCharge() {
        String nom = vue.getNom();
        String type = vue.getType();
        if (nom.isEmpty() || type.isEmpty()) {
            vue.message("Le nom et le type de la charge sont obligatoires.", false);
            return;
        }
        BigDecimal montant = lireMontant(vue.getMontantPrevuTexte(), "Le montant prévu");
        if (montant == null) {
            return;
        }
        String periodicite = vue.getPeriodicite();
        executer(() -> {
            chargeService.creer(role, nom, type, montant, periodicite, ID_CABINET);
            return lireTout();
        }, d -> {
            vue.afficher(d.charges(), d.depenses());
            vue.viderFormCharge();
            vue.message("Charge « " + nom + " » créée.", true);
        });
    }

    private void enregistrerDepense() {
        Charge charge = vue.getChargeSelectionnee();
        if (charge == null) {
            vue.message("Créez d'abord une charge, puis sélectionnez-la.", false);
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(vue.getDateTexte());
        } catch (DateTimeParseException e) {
            vue.message("La date doit avoir la forme aaaa-mm-jj (exemple : 2026-11-29).", false);
            return;
        }
        BigDecimal montant = lireMontant(vue.getMontantTexte(), "Le montant de la dépense");
        if (montant == null) {
            return;
        }
        String description = vue.getDescription();
        var mode = vue.getMode();
        executer(() -> {
            depenseService.enregistrer(role, charge.getIdCharge(), date, montant, description, mode);
            return lireTout();
        }, d -> {
            vue.afficher(d.charges(), d.depenses());
            vue.viderFormDepense();
            vue.message("Dépense de " + montant + " MAD enregistrée : la caisse a diminué.", true);
        });
    }

    private Donnees lireTout() {
        return new Donnees(chargeService.lister(role, ID_CABINET), depenseService.lister(role));
    }

    /** Retourne null (et affiche un message près du formulaire) si le montant est invalide. */
    private BigDecimal lireMontant(String texte, String champ) {
        try {
            BigDecimal m = new BigDecimal(texte.replace(',', '.'));
            if (m.signum() <= 0) {
                vue.message(champ + " doit être strictement positif.", false);
                return null;
            }
            return m;
        } catch (NumberFormatException e) {
            vue.message(champ + " doit être un nombre (exemple : 3500 ou 3500.50).", false);
            return null;
        }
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
                    LOG.log(Level.WARNING, "Échec de l'opération charges/dépenses", cause);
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