package com.dentagest.securite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.dentagest.domain.TypeRole;
import com.dentagest.exceptions.AccesRefuseException;
import org.junit.After;
import org.junit.Test;

/**
 * Vérifie le contrôle des droits (BF-04, CA-04) sans base de données.
 * La matrice testée est celle du cahier des charges, mise à jour après les remarques du professeur :
 * l'administrateur gère seulement les comptes et les cabinets.
 */
public class ControleAccesTest {

    private final ControleAcces controle = new ControleAccesImpl();

    @After
    public void fermerSession() {
        UtilisateurCourant.fermerSession();
    }

    @Test
    public void administrateurGereLesComptesEtLeCabinet() {
        UtilisateurCourant.simuler("admin", TypeRole.ADMINISTRATEUR);
        assertTrue(controle.peutGerer(Droit.COMPTES));
        assertTrue(controle.peutGerer(Droit.CABINET));
        controle.verifierGestion(Droit.COMPTES); // ne doit pas lever d'exception
    }

    @Test
    public void administrateurNAccedePasAuxPatients() {
        UtilisateurCourant.simuler("admin", TypeRole.ADMINISTRATEUR);
        assertFalse(controle.peutConsulter(Droit.PATIENTS));
    }

    @Test
    public void secretaireGereLesPatientsMaisPasLesComptes() {
        UtilisateurCourant.simuler("secretaire", TypeRole.SECRETAIRE);
        assertTrue(controle.peutGerer(Droit.PATIENTS));
        assertFalse(controle.peutGerer(Droit.COMPTES));
    }

    /** CA-04 : l'action est refusée par le service même si le menu est masqué. */
    @Test(expected = AccesRefuseException.class)
    public void secretaireRefuseeSurLesComptes() {
        UtilisateurCourant.simuler("secretaire", TypeRole.SECRETAIRE);
        controle.verifierGestion(Droit.COMPTES);
    }

    /**
     * BNF-01 / BNF-02 : la secrétaire ouvre la partie administrative du dossier,
     * mais une opération clinique (observations, antécédents) lui est refusée.
     */
    @Test
    public void secretaireConsulteLeDossierSansLesDonneesMedicales() {
        UtilisateurCourant.simuler("secretaire", TypeRole.SECRETAIRE);
        assertTrue(controle.peutConsulter(Droit.DOSSIER_MEDICAL));
        assertFalse(controle.peutGerer(Droit.DOSSIER_MEDICAL));
        assertFalse(controle.peutConsulter(Droit.ANTECEDENTS));
        try {
            controle.verifierGestion(Droit.DOSSIER_MEDICAL);
            fail("La secrétaire ne doit pas modifier les données médicales du dossier");
        } catch (AccesRefuseException attendu) {
            assertTrue(attendu.getMessage().contains("Secrétaire"));
        }
    }

    /** Remarque du professeur : le médecin a les mêmes droits que la secrétaire sur les patients. */
    @Test
    public void medecinGereLesPatientsCommeLaSecretaire() {
        UtilisateurCourant.simuler("medecin", TypeRole.MEDECIN);
        assertTrue(controle.peutGerer(Droit.PATIENTS));
        assertTrue(controle.peutGerer(Droit.DOSSIER_MEDICAL));
        controle.verifierGestion(Droit.PATIENTS); // ne doit pas lever d'exception
    }

    @Test(expected = AccesRefuseException.class)
    public void sansSessionToutEstRefuse() {
        controle.verifierConsultation(Droit.PATIENTS);
    }

    /** Remarque du professeur : l'administrateur n'a que les utilisateurs et les cabinets. */
    @Test
    public void administrateurNAQueLesComptesEtLesCabinets() {
        for (Droit droit : Droit.values()) {
            NiveauAcces niveau = droit.niveauPour(TypeRole.ADMINISTRATEUR);
            boolean attendu = droit == Droit.COMPTES || droit == Droit.CABINET
                    || droit == Droit.AUTHENTIFICATION;
            assertEquals(droit.name(), attendu ? NiveauAcces.GERER : NiveauAcces.AUCUN, niveau);
        }
    }

    @Test
    public void nouvelleRepartitionDesDroitsRetiresALAdministrateur() {
        assertEquals(NiveauAcces.GERER, Droit.CATALOGUE_ACTES.niveauPour(TypeRole.MEDECIN));
        assertEquals(NiveauAcces.CONSULTER, Droit.CATALOGUE_ACTES.niveauPour(TypeRole.SECRETAIRE));
        assertEquals(NiveauAcces.GERER, Droit.CAISSE.niveauPour(TypeRole.SECRETAIRE));
        assertEquals(NiveauAcces.CONSULTER, Droit.CAISSE.niveauPour(TypeRole.MEDECIN));
        assertEquals(NiveauAcces.GERER, Droit.CHARGES_DEPENSES.niveauPour(TypeRole.MEDECIN));
        assertEquals(NiveauAcces.CONSULTER, Droit.CHARGES_DEPENSES.niveauPour(TypeRole.SECRETAIRE));
    }

    /** BF-11 : seul le médecin gère les antécédents. */
    @Test
    public void seulLeMedecinGereLesAntecedents() {
        assertEquals(NiveauAcces.GERER, Droit.ANTECEDENTS.niveauPour(TypeRole.MEDECIN));
        assertEquals(NiveauAcces.AUCUN, Droit.ANTECEDENTS.niveauPour(TypeRole.SECRETAIRE));
        assertEquals(NiveauAcces.AUCUN, Droit.ANTECEDENTS.niveauPour(TypeRole.ADMINISTRATEUR));
    }
}
