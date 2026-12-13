package com.dentagest.service.impl;

import com.dentagest.domain.JetonConnexion;
import com.dentagest.domain.User;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.repository.api.JetonConnexionRepo;
import com.dentagest.repository.api.UserRepo;
import com.dentagest.securite.FichierJetonLocal;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.AuthService;
import com.dentagest.service.api.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Authentification (BF-01) et « Se souvenir de moi ».
 *
 * Principe du « Se souvenir de moi » :
 *  1. à la connexion, si la case est cochée, on tire un jeton aléatoire (32 octets) ;
 *  2. le jeton est écrit dans un fichier du poste, et son HASH SHA-256 est enregistré en base ;
 *  3. au lancement suivant, on relit le fichier, on hache le jeton et on cherche ce hash en base ;
 *  4. s'il existe, n'est pas expiré et que le compte est toujours actif, la session s'ouvre sans mot de passe.
 * Quelqu'un qui lit la base ne voit que des hash : il ne peut pas fabriquer le fichier d'un poste.
 */
public class AuthServiceImpl implements AuthService {

    /** CA-01 : même message pour un login inconnu, un mauvais mot de passe ou un compte désactivé. */
    public static final String MESSAGE_ECHEC = "Login ou mot de passe incorrect.";
    /** Durée de validité d'un jeton « Se souvenir de moi ». */
    private static final int DUREE_JETON_JOURS = 30;
    private static final int TAILLE_JETON_OCTETS = 32;

    private final UserRepo userRepo;
    private final JetonConnexionRepo jetonRepo;
    private final PasswordEncoder passwordEncoder;
    private final FichierJetonLocal fichierJeton;
    private final SecureRandom aleatoire = new SecureRandom();

    public AuthServiceImpl(UserRepo userRepo, JetonConnexionRepo jetonRepo, PasswordEncoder passwordEncoder,
                           FichierJetonLocal fichierJeton) {
        this.userRepo = userRepo;
        this.jetonRepo = jetonRepo;
        this.passwordEncoder = passwordEncoder;
        this.fichierJeton = fichierJeton;
    }

    @Override
    public void connecter(String login, String motDePasse, boolean seSouvenir) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new ServiceException("Saisissez votre login et votre mot de passe.");
        }
        User user = userRepo.findByLogin(login.trim());
        // Les trois causes d'échec donnent le même message : on ne révèle pas si le login existe.
        if (user == null || !passwordEncoder.correspond(motDePasse, user.getMotDePasse()) || !user.estActif()) {
            throw new ServiceException(MESSAGE_ECHEC);
        }

        jetonRepo.deleteExpires();
        oublierJetonDuPoste(); // un éventuel ancien jeton (autre compte) n'a plus de raison d'exister
        if (seSouvenir) {
            String jeton = nouveauJeton();
            LocalDateTime expiration = LocalDateTime.now().plusDays(DUREE_JETON_JOURS);
            jetonRepo.save(new JetonConnexion(null, user.getIdUser(), hacher(jeton), expiration));
            fichierJeton.ecrire(jeton);
        }
        ouvrirSession(user);
    }

    @Override
    public boolean reconnecterAutomatiquement() {
        String jeton = fichierJeton.lire();
        if (jeton == null) {
            return false; // case non cochée la dernière fois
        }
        JetonConnexion enregistre = jetonRepo.findValide(hacher(jeton));
        if (enregistre == null) {
            fichierJeton.supprimer(); // jeton expiré ou supprimé : on redemande le mot de passe
            return false;
        }
        User user = userRepo.findById(enregistre.getIdUser());
        if (user == null || !user.estActif()) {
            // CA-02 : un compte désactivé ne rouvre pas de session, même avec un jeton.
            oublierJetonDuPoste();
            return false;
        }
        // Le rôle est relu en base : un changement de rôle s'applique bien à la session suivante (CA-03).
        ouvrirSession(user);
        return true;
    }

    @Override
    public void deconnecter() {
        try {
            oublierJetonDuPoste();
        } finally {
            UtilisateurCourant.fermerSession(); // la session se ferme même si la base ne répond pas
        }
    }

    // ------------------------------------------------------------------ outils

    private void ouvrirSession(User user) {
        UtilisateurCourant.ouvrirSession(user.getIdUser(), user.getLogin(), user.getNomComplet(),
                user.getTypeRole(), user.getIdCabinet());
    }

    /** Supprime le jeton du poste : la ligne en base et le fichier. */
    private void oublierJetonDuPoste() {
        String jeton = fichierJeton.lire();
        if (jeton != null) {
            jetonRepo.deleteByHash(hacher(jeton));
            fichierJeton.supprimer();
        }
    }

    /** 32 octets tirés au hasard, écrits en Base64 (43 caractères). Impossible à deviner. */
    private String nouveauJeton() {
        byte[] octets = new byte[TAILLE_JETON_OCTETS];
        aleatoire.nextBytes(octets);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }

    /**
     * Hash SHA-256 du jeton, en Base64 (44 caractères).
     * Pas besoin de PBKDF2 ici : le jeton est déjà aléatoire et long, on ne peut pas le deviner par essais.
     * Et sans sel, le même jeton donne toujours le même hash : on peut le chercher directement en base.
     */
    private String hacher(String jeton) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(jeton.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException("Hachage du jeton impossible", e);
        }
    }
}
