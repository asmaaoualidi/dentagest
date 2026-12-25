package com.dentagest.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.dentagest.exceptions.FinanceException;
import org.junit.Test;

/** Droits du module Finances selon la matrice du cahier des charges (BF-04, CA-04). */
public class AccessControlTest {

    @Test
    public void secretaire_factureEncaisseEtConsulteLaSituation() {
        assertTrue(AccessControl.autorise("Secrétaire", Action.FACTURER));
        assertTrue(AccessControl.autorise("SECRETAIRE", Action.ENREGISTRER_PAIEMENT));
        assertTrue(AccessControl.autorise("secretaire", Action.CONSULTER_SITUATION));
        assertTrue(AccessControl.autorise("SECRETAIRE", Action.EXPORTER_FACTURE_PDF));
    }

    @Test
    public void secretaire_neGerePasLesChargesNiLesDepenses() {
        assertFalse(AccessControl.autorise("SECRETAIRE", Action.GERER_CHARGES));
        assertFalse(AccessControl.autorise("SECRETAIRE", Action.ENREGISTRER_DEPENSE));
    }

    @Test
    public void medecin_gereLesChargesEtLesDepenses() {
        assertTrue(AccessControl.autorise("Médecin", Action.GERER_CHARGES));
        assertTrue(AccessControl.autorise("MEDECIN", Action.ENREGISTRER_DEPENSE));
    }

    /** Remarque du professeur : médecin et secrétaire ont les mêmes droits sur les factures du dossier. */
    @Test
    public void medecin_factureEtEncaisseCommeLaSecretaire() {
        assertTrue(AccessControl.autorise("MEDECIN", Action.FACTURER));
        assertTrue(AccessControl.autorise("MEDECIN", Action.ENREGISTRER_PAIEMENT));
        assertTrue(AccessControl.autorise("MEDECIN", Action.EXPORTER_FACTURE_PDF));
        assertTrue(AccessControl.autorise("MEDECIN", Action.CONSULTER_SITUATION));
    }

    @Test
    public void medecinEtSecretaire_ontLesMemesDroitsDeFacturation() {
        Action[] facturation = {Action.FACTURER, Action.ENREGISTRER_PAIEMENT,
                Action.EXPORTER_FACTURE_PDF, Action.CONSULTER_SITUATION};
        for (Action action : facturation) {
            assertTrue("Différence sur " + action,
                    AccessControl.autorise("MEDECIN", action) == AccessControl.autorise("SECRETAIRE", action));
        }
    }

    @Test
    public void caisse_secretaireEtMedecinPeuventLaConsulter() {
        assertTrue(AccessControl.autorise("SECRETAIRE", Action.CONSULTER_CAISSE));
        assertTrue(AccessControl.autorise("MEDECIN", Action.CONSULTER_CAISSE));
    }

    @Test
    public void administrateur_aAucunDroitFinancier() {
        for (Action action : Action.values()) {
            assertFalse("L'administrateur ne doit pas avoir " + action,
                    AccessControl.autorise("ADMINISTRATEUR", action));
        }
    }

    @Test
    public void roleAbsent_estRefuse() {
        for (Action action : Action.values()) {
            assertFalse(AccessControl.autorise(null, action));
        }
    }

    @Test
    public void actionHorsDroits_estRefuseMemeSiLeMenuEstMasque() {
        try {
            AccessControl.exiger("SECRETAIRE", Action.GERER_CHARGES);
            fail("Une secrétaire ne doit pas pouvoir gérer les charges.");
        } catch (FinanceException e) {
            assertTrue(e.getMessage().contains("non autorisée"));
        }
    }

    @Test
    public void administrateur_neFacturePas() {
        try {
            AccessControl.exiger("ADMINISTRATEUR", Action.ENREGISTRER_PAIEMENT);
            fail("L'administrateur ne doit pas pouvoir enregistrer un paiement.");
        } catch (FinanceException e) {
            assertTrue(e.getMessage().contains("non autorisée"));
        }
    }
}