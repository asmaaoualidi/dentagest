package com.dentagest.service.impl;

import com.dentagest.domain.JetonConnexion;
import com.dentagest.domain.User;
import com.dentagest.dto.utilisateur.ProfilDto;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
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
import java.util.LinkedHashMap;
import java.util.Map;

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

    @Override
    public void changerMotDePasse(String ancien, String nouveau, String confirmation) {
        if (!UtilisateurCourant.estConnecte() || UtilisateurCourant.getIdUser() == null) {
            throw new ServiceException("Aucune session ouverte.");
        }
        User user = userRepo.findById(UtilisateurCourant.getIdUser());
        if (user == null) {
            throw new ServiceException("Compte introuvable.");
        }

        // Une erreur par champ, affichée sous le champ concerné.
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (ancien == null || ancien.isEmpty()) {
            erreurs.put("ancien", "Le mot de passe actuel est obligatoire.");
        } else if (!passwordEncoder.correspond(ancien, user.getMotDePasse())) {
            erreurs.put("ancien", "Mot de passe actuel incorrect.");
        }
        if (nouveau == null || nouveau.isEmpty()) {
            erreurs.put("nouveau", "Le nouveau mot de passe est obligatoire.");
        } else {
            ReglesSaisie.motDePasse(erreurs, "nouveau", nouveau);
            if (!erreurs.containsKey("nouveau") && nouveau.equals(ancien)) {
                erreurs.put("nouveau", "Le nouveau mot de passe doit être différent de l'actuel.");
            }
        }
        if (confirmation == null || !confirmation.equals(nouveau)) {
            erreurs.put("confirmation", "La confirmation ne correspond pas au nouveau mot de passe.");
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        // Comme à la création du compte : on n'enregistre que le hash (BNF-01).
        userRepo.updateMotDePasse(user.getIdUser(), passwordEncoder.encoder(nouveau));
        // « Se souvenir de moi » : on garde le jeton de CE poste, on annule ceux des AUTRES postes.
        // Si quelqu'un d'autre connaissait l'ancien mot de passe et s'était connecté ailleurs, il perd l'accès.
        String jetonDuPoste = fichierJeton.lire();
        if (jetonDuPoste == null) {
            jetonRepo.deleteByUser(user.getIdUser()); // case non cochée ici : rien à garder
        } else {
            jetonRepo.deleteByUserSauf(user.getIdUser(), hacher(jetonDuPoste));
        }
    }

    @Override
    public ProfilDto monProfil() {
        User user = utilisateurConnecte();
        return versProfil(user);
    }

    @Override
    public ProfilDto modifierMonProfil(String nom, String prenom, String telephone) {
        User user = utilisateurConnecte();
        Map<String, String> erreurs = new LinkedHashMap<>();
        ReglesSaisie.nomPropre(erreurs, "nom", nom, "Le nom");
        ReglesSaisie.nomPropre(erreurs, "prenom", prenom, "Le prénom");
        ReglesSaisie.telephoneFacultatif(erreurs, "telephone", telephone);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        user.setNom(nom.trim());
        user.setPrenom(prenom.trim());
        user.setTelephone(ReglesSaisie.estVide(telephone) ? null : ReglesSaisie.sansEspaces(telephone.trim()));
        userRepo.update(user);
        ouvrirSession(user); // le nom affiché dans l'en-tête suit la modification
        return versProfil(user);
    }

    // ------------------------------------------------------------------ outils

    private User utilisateurConnecte() {
        if (!UtilisateurCourant.estConnecte() || UtilisateurCourant.getIdUser() == null) {
            throw new ServiceException("Aucune session ouverte.");
        }
        User user = userRepo.findById(UtilisateurCourant.getIdUser());
        if (user == null) {
            throw new ServiceException("Compte introuvable.");
        }
        return user;
    }

    private static ProfilDto versProfil(User user) {
        return new ProfilDto(user.getLogin(), user.getNom(), user.getPrenom(), user.getTelephone(),
                user.getTypeRole().getLibelle());
    }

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
