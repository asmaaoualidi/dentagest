package com.dentagest.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.dentagest.domain.CategorieAntecedent;
import com.dentagest.domain.Sexe;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.antecedent.AntecedentRequest;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.service.api.PasswordEncoder;
import com.dentagest.service.impl.AntecedentFormValidatorImpl;
import com.dentagest.service.impl.CabinetFormValidatorImpl;
import com.dentagest.service.impl.PatientFormValidatorImpl;
import com.dentagest.service.impl.Pbkdf2PasswordEncoder;
import com.dentagest.service.impl.UserFormValidatorImpl;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

/** Règles de saisie du module 1 et hachage des mots de passe (sans base de données). */
public class ValidateursTest {

    @Test
    public void compteValide() {
        UserCreateRequest r = new UserCreateRequest("Rami", "Sofia", "s.rami", "Secret123",
                "06 00 11 22 33", 3L, 1L, null, null);
        assertTrue(new UserFormValidatorImpl().valider(r, TypeRole.SECRETAIRE).isEmpty());
    }

    @Test
    public void medecinSansSpecialiteNiNumeroOrdre() {
        UserCreateRequest r = new UserCreateRequest("Tazi", "Leila", "dr.l", "Medecin123", "", 2L, 1L, "", "");
        Map<String, String> erreurs = new UserFormValidatorImpl().valider(r, TypeRole.MEDECIN);
        assertTrue(erreurs.containsKey("specialite"));
        assertTrue(erreurs.containsKey("numeroOrdre"));
    }

    @Test
    public void motDePasseTropFaibleEtRoleManquant() {
        UserCreateRequest r = new UserCreateRequest("Rami", "Sofia", "s.rami", "abc", "", null, null, null, null);
        Map<String, String> erreurs = new UserFormValidatorImpl().valider(r, null);
        assertTrue(erreurs.containsKey("motDePasse"));
        assertTrue(erreurs.containsKey("role"));
        assertTrue(erreurs.containsKey("cabinet")); // plusieurs cabinets : le cabinet est obligatoire
    }

    @Test
    public void administrateurSansCabinetAccepte() {
        UserCreateRequest r = new UserCreateRequest("Alaoui", "Karim", "k.admin", "Secret123", "", 1L, null, null, null);
        assertTrue(new UserFormValidatorImpl().valider(r, TypeRole.ADMINISTRATEUR).isEmpty());
    }

    @Test
    public void secretaireSansCabinetRefusee() {
        UserCreateRequest r = new UserCreateRequest("Rami", "Sofia", "s.rami", "Secret123", "", 3L, null, null, null);
        assertTrue(new UserFormValidatorImpl().valider(r, TypeRole.SECRETAIRE).containsKey("cabinet"));
    }

    @Test
    public void patientChampsObligatoires() {
        PatientCreateRequest vide = new PatientCreateRequest("", "", "", null, null, "", "");
        Map<String, String> erreurs = new PatientFormValidatorImpl().valider(vide);
        assertTrue(erreurs.keySet().containsAll(java.util.List.of("cin", "nom", "prenom", "dateNaissance", "sexe")));
    }

    @Test
    public void patientNeDansLeFuturRefuse() {
        PatientCreateRequest r = new PatientCreateRequest("AB123456", "Alami", "Hiba",
                LocalDate.now().plusDays(1), Sexe.FEMME, "", "");
        assertTrue(new PatientFormValidatorImpl().valider(r).containsKey("dateNaissance"));
    }

    @Test
    public void iceDoitAvoirQuinzeChiffres() {
        CabinetRequest r = new CabinetRequest("Cabinet", "Rabat", "0537000000", "", "12345");
        assertEquals(1, new CabinetFormValidatorImpl().valider(r).size());
        assertTrue(new CabinetFormValidatorImpl().valider(r).containsKey("ice"));
    }

    @Test
    public void motDePasseHacheEtVerifie() {
        PasswordEncoder encoder = new Pbkdf2PasswordEncoder();
        String hash1 = encoder.encoder("Admin@2026");
        String hash2 = encoder.encoder("Admin@2026");
        assertFalse(hash1.contains("Admin@2026"));   // jamais en clair
        assertNotEquals(hash1, hash2);               // sel différent à chaque fois
        assertTrue(encoder.correspond("Admin@2026", hash1));
        assertFalse(encoder.correspond("admin@2026", hash1));
    }

    /** BF-11 : nom et catégorie obligatoires. */
    @Test
    public void antecedentNomEtCategorieObligatoires() {
        Map<String, String> erreurs = new AntecedentFormValidatorImpl().valider(new AntecedentRequest("  ", null));
        assertTrue(erreurs.containsKey("nom"));
        assertTrue(erreurs.containsKey("categorie"));
    }

    @Test
    public void antecedentValide() {
        AntecedentRequest r = new AntecedentRequest("Allergie à l'aspirine", CategorieAntecedent.ALLERGIE);
        assertTrue(new AntecedentFormValidatorImpl().valider(r).isEmpty());
    }
}
