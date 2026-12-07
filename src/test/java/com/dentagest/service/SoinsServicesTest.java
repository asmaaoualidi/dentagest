package com.dentagest.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.dentagest.domain.TypeRole;
import com.dentagest.dto.catalogue.MedicamentRequest;
import com.dentagest.dto.certificat.CertificatRequest;
import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import com.dentagest.dto.ordonnance.PrescriptionRequest;
import com.dentagest.exceptions.AccesRefuseException;
import com.dentagest.pdf.DocumentsPdfService;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.ControleAccesImpl;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.impl.CertificatFormValidatorImpl;
import com.dentagest.service.impl.CertificatServiceImpl;
import com.dentagest.service.impl.ConsultationFormValidatorImpl;
import com.dentagest.service.impl.ConsultationServiceImpl;
import com.dentagest.service.impl.MedicamentFormValidatorImpl;
import com.dentagest.service.impl.MedicamentServiceImpl;
import com.dentagest.service.impl.OrdonnanceFormValidatorImpl;
import com.dentagest.service.impl.OrdonnanceServiceImpl;
import java.math.BigDecimal;
import java.util.List;
import org.junit.After;
import org.junit.Test;

/**
 * Règles de saisie et droits du module 3 (sans base de données).
 * Le calcul 300 + 500 = 800 et la suppression refusée d'un médicament utilisé (RG-12)
 * se testent avec la base : voir com.dentagest.dev.DemoSoins.
 */
public class SoinsServicesTest {

    private final ControleAcces acces = new ControleAccesImpl();

    @After
    public void fermerSession() {
        UtilisateurCourant.fermerSession();
    }

    // ---------------------------------------------------------------- ordonnances (CA-19, CA-20)

    @Test
    public void ordonnanceSansPrescriptionRefusee() {
        var erreurs = new OrdonnanceFormValidatorImpl().valider(new OrdonnanceCreateRequest(1L, List.of()));
        assertTrue(erreurs.containsKey("prescriptions"));
    }

    @Test
    public void quantiteZeroOuNegativeRefusee() {
        var zero = new OrdonnanceFormValidatorImpl().valider(
                new OrdonnanceCreateRequest(1L, List.of(new PrescriptionRequest(1L, 0, "x"))));
        assertTrue(zero.containsKey("quantite1"));
        var negative = new OrdonnanceFormValidatorImpl().valider(
                new OrdonnanceCreateRequest(1L, List.of(new PrescriptionRequest(1L, -2, "x"))));
        assertTrue(negative.containsKey("quantite1"));
    }

    @Test
    public void ordonnanceValideAcceptee() {
        var erreurs = new OrdonnanceFormValidatorImpl().valider(new OrdonnanceCreateRequest(1L,
                List.of(new PrescriptionRequest(1L, 2, "1 gélule 3 fois par jour"),
                        new PrescriptionRequest(2L, 1, null))));
        assertTrue(erreurs.isEmpty());
    }

    // ---------------------------------------------------------------- certificats (CA-22)

    @Test
    public void reposNegatifRefuse() {
        var erreurs = new CertificatFormValidatorImpl().valider(new CertificatRequest(1L, -1, "Repos"));
        assertTrue(erreurs.containsKey("dureeRepos"));
    }

    @Test
    public void reposZeroAccepte() {
        assertTrue(new CertificatFormValidatorImpl().valider(new CertificatRequest(1L, 0, "Aptitude")).isEmpty());
    }

    @Test
    public void certificatSansContenuRefuse() {
        assertTrue(new CertificatFormValidatorImpl().valider(new CertificatRequest(1L, 2, "  "))
                .containsKey("contenu"));
    }

    // ---------------------------------------------------------------- médicaments (BF-21)

    @Test
    public void medicamentSansNomRefuse() {
        assertTrue(new MedicamentFormValidatorImpl().valider(new MedicamentRequest(null, " ", "Gélule", "500 mg"))
                .containsKey("nom"));
    }

    @Test
    public void medicamentValideAccepte() {
        assertTrue(new MedicamentFormValidatorImpl().valider(new MedicamentRequest(null, "Aspirine", null, null))
                .isEmpty());
    }

    // ---------------------------------------------------------------- actes réalisés (BF-16)

    @Test
    public void numeroDeDentFacultatifEtFormatFDI() {
        var v = new ConsultationFormValidatorImpl();
        assertTrue(v.valider(new ActeRealiseRequest(1L, 1L, null, null)).isEmpty());
        assertTrue(v.valider(new ActeRealiseRequest(1L, 1L, "38", null)).isEmpty());
        assertTrue(v.valider(new ActeRealiseRequest(1L, 1L, "39", null)).containsKey("numeroDent"));
        assertTrue(v.valider(new ActeRealiseRequest(1L, 1L, "9", null)).containsKey("numeroDent"));
    }

    @Test
    public void prixAppliqueNegatifRefuse() {
        assertTrue(new ConsultationFormValidatorImpl()
                .valider(new ActeRealiseRequest(1L, 1L, null, new BigDecimal("-5"))).containsKey("prixApplique"));
    }

    // ---------------------------------------------------------------- droits (BF-04, CA-04)
    // Les repositories sont null : le refus doit arriver AVANT tout accès à la base.

    @Test
    public void secretaireNaAucunDroitSurLesSoins() {
        UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE);
        refuse(() -> new ConsultationServiceImpl(null, null, new ConsultationFormValidatorImpl(), acces, null)
                .trouverParId(1L));
        refuse(() -> new OrdonnanceServiceImpl(null, null, null, new OrdonnanceFormValidatorImpl(), acces, null)
                .listerParConsultation(1L));
        refuse(() -> new CertificatServiceImpl(null, null, new CertificatFormValidatorImpl(), acces)
                .listerParConsultation(1L));
    }

    @Test
    public void medecinNePeutPasModifierLeCatalogueDesMedicaments() {
        UtilisateurCourant.simuler("medecin.test", TypeRole.MEDECIN);
        refuse(() -> new MedicamentServiceImpl(null, new MedicamentFormValidatorImpl(), acces)
                .creer(new MedicamentRequest(null, "Aspirine", null, null)));
        refuse(() -> new MedicamentServiceImpl(null, new MedicamentFormValidatorImpl(), acces).supprimer(1L));
    }

    @Test
    public void administrateurNePeutPasEtablirUneOrdonnance() {
        UtilisateurCourant.simuler("admin.test", TypeRole.ADMINISTRATEUR);
        refuse(() -> new OrdonnanceServiceImpl(null, null, null, new OrdonnanceFormValidatorImpl(), acces, null)
                .creer(new OrdonnanceCreateRequest(1L, List.of(new PrescriptionRequest(1L, 1, null)))));
    }

    @Test
    public void aucuneSessionRefuse() {
        refuse(() -> new ConsultationServiceImpl(null, null, new ConsultationFormValidatorImpl(), acces, null)
                .trouverParId(1L));
    }

    @Test
    public void exportPdfReserveAuMedecin() {
        UtilisateurCourant.simuler("secretaire.test", TypeRole.SECRETAIRE);
        refuse(() -> new DocumentsPdfService(null, acces).exporterCertificat(null, null, "Patient", "Médecin"));
    }

    private void refuse(Runnable action) {
        try {
            action.run();
            fail("L'action aurait dû être refusée (AccesRefuseException).");
        } catch (AccesRefuseException attendu) {
            assertFalse(attendu.getMessage().isEmpty());
        }
    }
}
