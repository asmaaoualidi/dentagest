package com.dentagest.ui.controller;

import com.dentagest.domain.Facture;
import com.dentagest.domain.Paiement;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.PaiementService;
import com.dentagest.ui.view.FacturePaiementPanel;
import com.dentagest.util.FacturePdfExporter;
import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;

/** Relie la vue aux services. Les appels à la base se font hors de l'EDT (SwingWorker). */
public class FacturePaiementController {

    private static final Logger LOG = Logger.getLogger(FacturePaiementController.class.getName());

    private record Resultat(Facture facture, BigDecimal reste, List<Paiement> paiements) { }

    private final FacturePaiementPanel vue;
    private final FactureService factureService;
    private final PaiementService paiementService;
    private final String role;
    private Long idFactureCourante; // facture affichée (lue et écrite uniquement sur l'EDT)
    private Resultat derniere;      // dernières données affichées (EDT uniquement)
    private Runnable apresChangement; // appelé après une facture établie ou un paiement enregistré

    public FacturePaiementController(FacturePaiementPanel vue, FactureService factureService,
                                     PaiementService paiementService, String role) {
        this.vue = vue;
        this.factureService = factureService;
        this.paiementService = paiementService;
        this.role = role;
        vue.setOnEtablir(this::etablirFacture);
        vue.setOnOuvrir(this::ouvrirFacture);
        vue.setOnPayer(this::enregistrerPaiement);
        vue.setOnPdf(this::exporterPdf);
    }

    private void etablirFacture() {
        Long idConsultation = lireEntier(vue.getConsultationTexte(), "Le numéro de consultation");
        if (idConsultation == null) {
            return;
        }
        executer(() -> {
            Facture f = factureService.creerDepuisConsultation(role, idConsultation);
            return lire(f.getIdFacture());
        }, r -> {
            afficher(r);
            vue.message("Facture " + r.facture().getNumero() + " établie : " + r.facture().getMontant() + " MAD.", true);
            notifierChangement();
        });
    }

    /** Appelé par l'onglet « Factures » du dossier médical : ouvre une facture choisie dans la liste. */
    public void ouvrir(Long idFacture) {
        executer(() -> lire(idFacture), r -> {
            afficher(r);
            vue.message("Facture " + r.facture().getNumero() + " ouverte.", true);
        });
    }

    /** Appelé par l'onglet « Factures » du dossier : établit la facture de la consultation choisie. */
    public void etablir(Long idConsultation) {
        executer(() -> {
            Facture f = factureService.creerDepuisConsultation(role, idConsultation);
            return lire(f.getIdFacture());
        }, r -> {
            afficher(r);
            vue.message("Facture " + r.facture().getNumero() + " établie : " + r.facture().getMontant() + " MAD.", true);
            notifierChangement();
        });
    }

    public void setApresChangement(Runnable action) {
        this.apresChangement = action;
    }

    private void notifierChangement() {
        if (apresChangement != null) {
            apresChangement.run();
        }
    }

    private void ouvrirFacture() {
        Long idFacture = lireEntier(vue.getIdFactureTexte(), "Le numéro de facture");
        if (idFacture == null) {
            return;
        }
        executer(() -> lire(idFacture), r -> {
            afficher(r);
            vue.message("Facture " + r.facture().getNumero() + " ouverte.", true);
        });
    }

    private void enregistrerPaiement() {
        if (idFactureCourante == null) {
            vue.message("Établissez ou ouvrez d'abord une facture.", false);
            return;
        }
        BigDecimal montant;
        try {
            montant = new BigDecimal(vue.getMontantTexte().replace(',', '.'));
        } catch (NumberFormatException e) {
            vue.message("Le montant doit être un nombre (exemple : 300 ou 300.50).", false);
            return;
        }
        if (montant.signum() <= 0) {
            vue.message("Le montant doit être strictement positif.", false);
            return;
        }
        Long idFacture = idFactureCourante;
        BigDecimal montantFinal = montant;
        var mode = vue.getMode();
        executer(() -> {
            paiementService.enregistrer(role, idFacture, montantFinal, mode);
            return lire(idFacture);
        }, r -> {
            afficher(r);
            vue.viderPaiement();
            vue.message("Paiement de " + montantFinal + " MAD enregistré. Reste à payer : " + r.reste() + " MAD.", true);
            notifierChangement();
        });
    }

    /** Exporte la facture affichée en PDF (BF-23). Ne crée ni facture ni paiement (CA-23). */
    private void exporterPdf() {
        if (derniere == null) {
            vue.message("Établissez ou ouvrez d'abord une facture.", false);
            return;
        }
        Resultat r = derniere;
        File fichier = vue.choisirFichierPdf("facture_" + r.facture().getNumero() + ".pdf");
        if (fichier == null) {
            return; // l'utilisateur a annulé
        }
        executer(() -> {
            FacturePdfExporter.exporter(r.facture(), r.reste(), r.paiements(), fichier);
            return fichier;
        }, f -> vue.message("PDF enregistré : " + f.getAbsolutePath(), true));
    }

    private Resultat lire(Long idFacture) {
        Facture f = factureService.trouver(role, idFacture);
        return new Resultat(f, paiementService.resteAPayer(role, idFacture),
                paiementService.historique(role, idFacture));
    }

    private void afficher(Resultat r) {
        derniere = r;
        idFactureCourante = r.facture().getIdFacture();
        vue.afficher(r.facture(), r.reste(), r.paiements());
    }

    /** Retourne null (et affiche un message près du formulaire) si la valeur est invalide. */
    private Long lireEntier(String texte, String champ) {
        try {
            long v = Long.parseLong(texte);
            if (v <= 0) {
                vue.message(champ + " doit être un nombre positif.", false);
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            vue.message(champ + " doit être un nombre entier (exemple : 2).", false);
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
                    LOG.log(Level.WARNING, "Échec de l'opération facture/paiement", cause);
                    vue.message(cause instanceof FinanceException
                            ? cause.getMessage()
                            : "La base est momentanément indisponible. Réessayez dans un instant.", false);
                } finally {
                    vue.setChargement(false);
                    // Le bouton Payer ne se réactive que si une facture avec un reste est affichée :
                    // afficher() s'en occupe en cas de succès ; en cas d'erreur on le rétablit ici.
                    if (idFactureCourante != null) {
                        vue.reactiverPaiementSiPossible();
                    }
                }
            }
        }.execute();
    }
}