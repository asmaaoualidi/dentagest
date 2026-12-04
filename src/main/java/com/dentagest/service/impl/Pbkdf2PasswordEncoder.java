package com.dentagest.service.impl;

import com.dentagest.exceptions.ServiceException;
import com.dentagest.service.api.PasswordEncoder;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage PBKDF2 avec sel aléatoire, fourni par le JDK (aucune bibliothèque à ajouter).
 *
 * Format enregistré : pbkdf2$iterations$sel$hash
 * Le sel est différent pour chaque compte : deux mots de passe identiques donnent deux hash différents.
 */
public class Pbkdf2PasswordEncoder implements PasswordEncoder {

    private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int TAILLE_CLE_BITS = 256;
    private static final int TAILLE_SEL_OCTETS = 16;

    private final SecureRandom aleatoire = new SecureRandom();

    @Override
    public String encoder(String motDePasse) {
        byte[] sel = new byte[TAILLE_SEL_OCTETS];
        aleatoire.nextBytes(sel);
        byte[] hash = calculer(motDePasse, sel, ITERATIONS);
        return "pbkdf2$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(sel) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    @Override
    public boolean correspond(String motDePasse, String hashEnregistre) {
        if (motDePasse == null || hashEnregistre == null) {
            return false;
        }
        String[] parties = hashEnregistre.split("\\$");
        if (parties.length != 4 || !parties[0].equals("pbkdf2")) {
            return false;
        }
        int iterations = Integer.parseInt(parties[1]);
        byte[] sel = Base64.getDecoder().decode(parties[2]);
        byte[] hashAttendu = Base64.getDecoder().decode(parties[3]);
        byte[] hashCalcule = calculer(motDePasse, sel, iterations);
        // Comparaison en temps constant : ne révèle pas à quel octet la comparaison échoue.
        return MessageDigest.isEqual(hashAttendu, hashCalcule);
    }

    private byte[] calculer(String motDePasse, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, iterations, TAILLE_CLE_BITS);
            SecretKeyFactory fabrique = SecretKeyFactory.getInstance(ALGORITHME);
            return fabrique.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new ServiceException("Hachage du mot de passe impossible", e);
        }
    }
}
