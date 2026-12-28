package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.tableaudebord.LigneCabinetDto;
import com.dentagest.dto.tableaudebord.StatistiquesAdminDto;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.controller.TableauDeBordController;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Test manuel du tableau de bord de l'administrateur AVEC la base
 * (clic droit > Run 'DemoTableauDeBord.main()'). Avant : exécuter schema.sql.
 * Les nombres affichés sont comparés à des comptages faits directement dans la base.
 */
public class DemoTableauDeBord {

    private static int echecs = 0;

    public static void main(String[] args) throws SQLException {
        ApplicationContext ctx = ApplicationContext.getInstance();
        Connection connection = ctx.getConnection();
        TableauDeBordController controller = ctx.getTableauDeBordController();

        // 1. L'administrateur voit les chiffres.
        UtilisateurCourant.simuler("k.alaoui", TypeRole.ADMINISTRATEUR, 1L);
        Resultat<StatistiquesAdminDto> resultat = controller.statistiquesAdministrateur();
        verifier("l'administrateur ouvre le tableau de bord", resultat.succes());
        if (resultat.succes()) {
            StatistiquesAdminDto s = resultat.valeur();
            System.out.println("   comptes actifs = " + s.comptesActifs() + ", désactivés = " + s.comptesDesactives()
                    + ", médecins actifs = " + s.medecinsActifs() + ", cabinets = " + s.cabinets());
            for (LigneCabinetDto l : s.parCabinet()) {
                System.out.println("   " + l);
            }
            // Les nombres attendus sont recomptés directement dans la base :
            // le test reste juste même si des comptes ont été ajoutés depuis schema.sql.
            verifier("nombre de cabinets", s.cabinets() == compter(connection, "SELECT COUNT(*) FROM cabinet"));
            verifier("comptes actifs", s.comptesActifs()
                    == compter(connection, "SELECT COUNT(*) FROM `user` WHERE statut = 'ACTIF'"));
            verifier("comptes désactivés", s.comptesDesactives()
                    == compter(connection, "SELECT COUNT(*) FROM `user` WHERE statut = 'DESACTIVE'"));
            int somme = 0;
            for (LigneCabinetDto l : s.parCabinet()) {
                somme += l.comptesActifs();
            }
            // Les administrateurs ne sont rattachés à aucun cabinet : ils n'apparaissent dans aucune ligne.
            int actifsSansCabinet = compter(connection,
                    "SELECT COUNT(*) FROM `user` WHERE statut = 'ACTIF' AND cabinet_id IS NULL");
            verifier("comptes actifs des cabinets = total moins les comptes sans cabinet",
                    somme == s.comptesActifs() - actifsSansCabinet);
        }

        // 2. La secrétaire et le médecin sont refusés par le service, même sans passer par le menu (CA-04).
        UtilisateurCourant.simuler("n.idrissi", TypeRole.SECRETAIRE, 1L);
        verifier("la secrétaire est refusée", !controller.statistiquesAdministrateur().succes());
        UtilisateurCourant.simuler("dr.tazi", TypeRole.MEDECIN, 1L);
        verifier("le médecin est refusé", !controller.statistiquesAdministrateur().succes());

        UtilisateurCourant.fermerSession();
        System.out.println(echecs == 0 ? "Tout est OK." : echecs + " vérification(s) en échec.");
    }

    /** Exécute un SELECT COUNT(*) et renvoie le nombre. */
    private static int compter(Connection connection, String sql) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void verifier(String description, boolean condition) {
        System.out.println((condition ? "OK     " : "ECHEC  ") + description);
        if (!condition) {
            echecs++;
        }
    }
}
