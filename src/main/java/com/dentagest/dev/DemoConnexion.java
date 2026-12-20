package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.utilisateur.ProfilDto;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.jdbcMySql.JetonConnexionRepoImpl;
import com.dentagest.repository.jdbcMySql.UserRepoImpl;
import com.dentagest.securite.FichierJetonLocal;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.AuthService;
import com.dentagest.service.api.UserService;
import com.dentagest.service.impl.AuthServiceImpl;
import com.dentagest.service.impl.Pbkdf2PasswordEncoder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * Test manuel de l'authentification AVEC la base (clic droit > Run 'DemoConnexion.main()').
 * Avant : exécuter schema.sql (comptes de démonstration).
 *
 * Le jeton est écrit dans un fichier temporaire : le vrai fichier « Se souvenir de moi » du poste
 * n'est pas touché. Le programme affiche OK ou ECHEC pour chaque vérification :
 *   - CA-01 : bons identifiants acceptés ; mauvais refusés avec un message générique ;
 *   - CA-02 : un compte désactivé ne peut pas se connecter ;
 *   - « Se souvenir de moi » : jeton créé, session rouverte au lancement suivant, jeton supprimé à la déconnexion ;
 *   - « Changer son mot de passe » : erreurs refusées ; « Se souvenir de moi » garde ce poste, annule les autres ;
 *   - mot de passe remplacé par l'administrateur : « Se souvenir de moi » annulé sur tous les postes.
 * Le mot de passe de dr.benjelloun est changé pendant le test, puis remis à Medecin@2026.
 */
public class DemoConnexion {

    private static int echecs = 0;

    public static void main(String[] args) throws SQLException, IOException {
        ApplicationContext ctx = ApplicationContext.getInstance();
        Connection connection = ctx.getConnection();
        Path fichierTest = Files.createTempFile("dentagest-jeton", ".txt");
        Files.delete(fichierTest);
        FichierJetonLocal fichier = new FichierJetonLocal(fichierTest);
        AuthService auth = new AuthServiceImpl(new UserRepoImpl(connection), new JetonConnexionRepoImpl(connection),
                new Pbkdf2PasswordEncoder(), fichier);

        // ---- CA-01 : identifiants corrects
        auth.connecter("n.idrissi", "Secretaire@2026", false);
        verifier("CA-01 : n.idrissi se connecte avec le bon mot de passe", UtilisateurCourant.estConnecte());
        verifier("CA-01 : le rôle vient du compte (secrétaire)",
                UtilisateurCourant.getRole() == TypeRole.SECRETAIRE);
        verifier("Sans la case cochée, aucun jeton n'est créé", fichier.lire() == null);

        // ---- Mon profil (comme getCurrentProfile / updateCurrentProfile du code du professeur)
        ProfilDto profil = auth.monProfil();
        verifier("Profil : c'est bien le compte connecté", "n.idrissi".equals(profil.login()));
        try {
            auth.modifierMonProfil("Idrissi2", profil.prenom(), "12");
            verifier("Profil : nom avec chiffre et téléphone faux refusés", false);
        } catch (ValidationException e) {
            verifier("Profil : nom avec chiffre et téléphone faux refusés",
                    e.getErreurs().containsKey("nom") && e.getErreurs().containsKey("telephone"));
        }
        auth.modifierMonProfil(profil.nom(), profil.prenom(), "0611223344");
        verifier("Profil : le téléphone est modifié", "0611223344".equals(auth.monProfil().telephone()));
        auth.modifierMonProfil(profil.nom(), profil.prenom(), profil.telephone()); // valeur de départ
        auth.deconnecter();
        verifier("Déconnexion : plus de session ouverte", !UtilisateurCourant.estConnecte());

        // ---- CA-01 : identifiants incorrects, même message dans tous les cas
        String messageMauvaisMotDePasse = messageEchec(auth, "n.idrissi", "faux");
        String messageLoginInconnu = messageEchec(auth, "inconnu", "Secretaire@2026");
        verifier("CA-01 : mauvais mot de passe refusé", messageMauvaisMotDePasse != null);
        verifier("CA-01 : login inconnu refusé", messageLoginInconnu != null);
        verifier("CA-01 : le message est le même (générique)",
                AuthServiceImpl.MESSAGE_ECHEC.equals(messageMauvaisMotDePasse)
                        && AuthServiceImpl.MESSAGE_ECHEC.equals(messageLoginInconnu));

        // ---- CA-02 : compte désactivé (h.mansouri), même avec le bon mot de passe
        verifier("CA-02 : le compte désactivé est refusé",
                AuthServiceImpl.MESSAGE_ECHEC.equals(messageEchec(auth, "h.mansouri", "Secretaire@2026")));

        // ---- Se souvenir de moi
        int jetonsAvant = compter(connection);
        auth.connecter("dr.tazi", "Medecin@2026", true);
        String jeton = fichier.lire();
        verifier("Case cochée : un jeton est écrit dans le fichier du poste", jeton != null);
        verifier("Case cochée : une ligne de plus dans jeton_connexion", compter(connection) == jetonsAvant + 1);
        verifier("La base contient le hash, pas le jeton lui-même", !jetonEnClairEnBase(connection, jeton));

        UtilisateurCourant.fermerSession(); // on simule la fermeture puis la relance de l'application
        boolean reconnecte = auth.reconnecterAutomatiquement();
        verifier("Lancement suivant : la session s'ouvre sans mot de passe", reconnecte);
        verifier("Lancement suivant : c'est bien dr.tazi, médecin",
                "dr.tazi".equals(UtilisateurCourant.getLogin()) && UtilisateurCourant.getRole() == TypeRole.MEDECIN);

        auth.deconnecter();
        verifier("Déconnexion : le fichier du poste est supprimé", fichier.lire() == null);
        verifier("Déconnexion : la ligne en base est supprimée", compter(connection) == jetonsAvant);
        verifier("Après déconnexion : le mot de passe est redemandé", !auth.reconnecterAutomatiquement());

        // ---- Jeton falsifié : un fichier modifié à la main ne donne pas accès
        fichier.ecrire("jeton-invente-par-quelqu-un");
        verifier("Jeton inventé : refusé", !auth.reconnecterAutomatiquement());
        verifier("Jeton inventé : le fichier est effacé", fichier.lire() == null);

        // ---- Changer son mot de passe (dr.benjelloun), connecté sur deux postes
        // Poste A = le fichier de test déjà utilisé ; poste B = un deuxième fichier, comme un autre ordinateur.
        Path fichierPosteB = Files.createTempFile("dentagest-jeton-b", ".txt");
        Files.delete(fichierPosteB);
        FichierJetonLocal posteB = new FichierJetonLocal(fichierPosteB);
        AuthService authPosteB = new AuthServiceImpl(new UserRepoImpl(connection),
                new JetonConnexionRepoImpl(connection), new Pbkdf2PasswordEncoder(), posteB);
        authPosteB.connecter("dr.benjelloun", "Medecin@2026", true);
        UtilisateurCourant.fermerSession();
        auth.connecter("dr.benjelloun", "Medecin@2026", true);
        verifier("Deux postes : deux jetons pour le même compte", compter(connection) == jetonsAvant + 2);

        Map<String, String> erreurs = erreursChangement(auth, "faux", "Nouveau2026", "Nouveau2026");
        verifier("Changement : ancien mot de passe faux refusé", erreurs.containsKey("ancien"));
        erreurs = erreursChangement(auth, "Medecin@2026", "court1", "court1");
        verifier("Changement : nouveau mot de passe trop court refusé", erreurs.containsKey("nouveau"));
        erreurs = erreursChangement(auth, "Medecin@2026", "Nouveau2026", "Autre2026");
        verifier("Changement : confirmation différente refusée", erreurs.containsKey("confirmation"));
        erreurs = erreursChangement(auth, "Medecin@2026", "Nouveau2026", "Nouveau2026");
        verifier("Changement : accepté avec des valeurs correctes", erreurs.isEmpty());

        UtilisateurCourant.fermerSession();
        verifier("Changement par l'utilisateur : « Se souvenir de moi » reste sur CE poste",
                auth.reconnecterAutomatiquement());
        UtilisateurCourant.fermerSession();
        verifier("Changement par l'utilisateur : annulé sur l'AUTRE poste", !authPosteB.reconnecterAutomatiquement());
        verifier("Changement : l'ancien mot de passe ne marche plus",
                AuthServiceImpl.MESSAGE_ECHEC.equals(messageEchec(authPosteB, "dr.benjelloun", "Medecin@2026")));

        // ---- L'administrateur remplace le mot de passe : tout est annulé
        UtilisateurCourant.simuler("admin.test", TypeRole.ADMINISTRATEUR);
        remplacerParAdministrateur(ctx.getUserService(), 3L, "Reset2026");
        UtilisateurCourant.fermerSession();
        verifier("Changement par l'administrateur : « Se souvenir de moi » annulé sur tous les postes",
                !auth.reconnecterAutomatiquement() && compter(connection) == jetonsAvant);
        auth.connecter("dr.benjelloun", "Reset2026", true);
        verifier("Après l'administrateur : connexion avec le nouveau mot de passe, case cochée à nouveau",
                UtilisateurCourant.estConnecte() && fichier.lire() != null);
        auth.deconnecter();

        // On remet le mot de passe de départ, pour que les comptes de test restent les mêmes.
        UtilisateurCourant.simuler("admin.test", TypeRole.ADMINISTRATEUR);
        remplacerParAdministrateur(ctx.getUserService(), 3L, "Medecin@2026");
        UtilisateurCourant.fermerSession();

        System.out.println();
        System.out.println(echecs == 0 ? "Toutes les vérifications sont OK." : echecs + " vérification(s) en échec.");
    }

    /** Tente une connexion qui doit échouer et renvoie le message affiché, ou null si elle a réussi. */
    private static String messageEchec(AuthService auth, String login, String motDePasse) {
        try {
            auth.connecter(login, motDePasse, false);
            auth.deconnecter();
            return null;
        } catch (ServiceException e) {
            return e.getMessage();
        }
    }

    /** Comme le formulaire « Modifier » de l'administrateur : mêmes données, nouveau mot de passe. */
    private static void remplacerParAdministrateur(UserService users, Long idUser, String nouveauMotDePasse) {
        UserDto c = users.trouverParId(idUser);
        users.modifier(new UserUpdateRequest(c.idUser(), c.nom(), c.prenom(), c.login(), nouveauMotDePasse,
                c.telephone(), c.idRole(), c.idCabinet(), c.specialite(), c.numeroOrdre()));
    }

    /** Tente un changement de mot de passe et renvoie les erreurs par champ (vide = réussi). */
    private static Map<String, String> erreursChangement(AuthService auth, String ancien, String nouveau,
                                                         String confirmation) {
        try {
            auth.changerMotDePasse(ancien, nouveau, confirmation);
            return Map.of();
        } catch (ValidationException e) {
            return e.getErreurs();
        }
    }

    private static int compter(Connection connection) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM jeton_connexion");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static boolean jetonEnClairEnBase(Connection connection, String jeton) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT COUNT(*) FROM jeton_connexion WHERE jeton_hache = ?")) {
            ps.setString(1, jeton);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private static void verifier(String nom, boolean ok) {
        System.out.println((ok ? "OK     " : "ECHEC  ") + nom);
        if (!ok) {
            echecs++;
        }
    }
}
