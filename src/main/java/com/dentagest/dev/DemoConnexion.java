package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.TypeRole;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.repository.jdbcMySql.JetonConnexionRepoImpl;
import com.dentagest.repository.jdbcMySql.UserRepoImpl;
import com.dentagest.securite.FichierJetonLocal;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.AuthService;
import com.dentagest.service.impl.AuthServiceImpl;
import com.dentagest.service.impl.Pbkdf2PasswordEncoder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Test manuel de l'authentification AVEC la base (clic droit > Run 'DemoConnexion.main()').
 * Avant : exécuter schema.sql (comptes de démonstration).
 *
 * Le jeton est écrit dans un fichier temporaire : le vrai fichier « Se souvenir de moi » du poste
 * n'est pas touché. Le programme affiche OK ou ECHEC pour chaque vérification :
 *   - CA-01 : bons identifiants acceptés ; mauvais refusés avec un message générique ;
 *   - CA-02 : un compte désactivé ne peut pas se connecter ;
 *   - « Se souvenir de moi » : jeton créé, session rouverte au lancement suivant, jeton supprimé à la déconnexion.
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
