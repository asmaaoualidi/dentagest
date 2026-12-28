package com.dentagest.dev;

import com.dentagest.config.ApplicationContext;
import com.dentagest.domain.TypeRole;
import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.controller.RendezVousLectureController;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * Test manuel du volet « Rendez-vous » du dossier (BF-10) AVEC la base
 * (clic droit > Run 'DemoRendezVousDossier.main()'). Avant : exécuter schema.sql.
 * Le programme ajoute deux rendez-vous au patient 1 (cabinet de Rabat), vérifie, puis les supprime.
 */
public class DemoRendezVousDossier {

    private static final Long PATIENT_RABAT = 1L;
    private static final Long MEDECIN_TAZI = 2L;
    private static final String MOTIF_TEST = "DEMO-RDV";

    private static int echecs = 0;

    public static void main(String[] args) throws SQLException {
        ApplicationContext ctx = ApplicationContext.getInstance();
        Connection connection = ctx.getConnection();
        RendezVousLectureController controller = ctx.getRendezVousLectureController();
        supprimerRendezVousDeTest(connection);
        try {
            ajouterRendezVous(connection, "2026-12-01 09:00:00", "ANNULE");
            ajouterRendezVous(connection, "2027-01-05 10:30:00", "PLANIFIE");

            // 1. Secrétaire et médecin du cabinet de Rabat voient les deux rendez-vous, le plus récent d'abord.
            UtilisateurCourant.simuler("n.idrissi", TypeRole.SECRETAIRE, 1L);
            Resultat<List<RendezVousDossierDto>> r = controller.listerDuPatient(PATIENT_RABAT);
            verifier("la secrétaire voit les 2 rendez-vous", r.succes() && r.valeur().size() == 2);
            verifier("le plus récent est en premier", r.succes() && r.valeur().size() == 2
                    && r.valeur().get(0).dateHeure().getYear() == 2027);
            verifier("le nom du médecin est affiché", r.succes() && !r.valeur().isEmpty()
                    && r.valeur().get(0).nomMedecin().equals("Dr Tazi Leila"));
            UtilisateurCourant.simuler("dr.tazi", TypeRole.MEDECIN, 1L);
            verifier("le médecin voit aussi les rendez-vous", controller.listerDuPatient(PATIENT_RABAT).succes());

            // 2. Une secrétaire de Salé ne voit pas les rendez-vous d'un patient de Rabat.
            UtilisateurCourant.simuler("r.chami", TypeRole.SECRETAIRE, 2L);
            verifier("la secrétaire de Salé est refusée", !controller.listerDuPatient(PATIENT_RABAT).succes());

            // 3. L'administrateur n'a pas accès aux rendez-vous (matrice des autorisations).
            UtilisateurCourant.simuler("k.alaoui", TypeRole.ADMINISTRATEUR);
            verifier("l'administrateur est refusé", !controller.listerDuPatient(PATIENT_RABAT).succes());
        } finally {
            supprimerRendezVousDeTest(connection);
            UtilisateurCourant.fermerSession();
        }
        System.out.println(echecs == 0 ? "Tout est OK." : echecs + " vérification(s) en échec.");
    }

    private static void ajouterRendezVous(Connection c, String dateHeure, String statut) throws SQLException {
        String sql = "INSERT INTO rendez_vous (patient_id, medecin_id, date_heure, motif, statut) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, PATIENT_RABAT);
            ps.setLong(2, MEDECIN_TAZI);
            ps.setString(3, dateHeure);
            ps.setString(4, MOTIF_TEST);
            ps.setString(5, statut);
            ps.executeUpdate();
        }
    }

    private static void supprimerRendezVousDeTest(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM rendez_vous WHERE motif = ?")) {
            ps.setString(1, MOTIF_TEST);
            ps.executeUpdate();
        }
    }

    private static void verifier(String description, boolean condition) {
        System.out.println((condition ? "OK     " : "ECHEC  ") + description);
        if (!condition) {
            echecs++;
        }
    }
}
