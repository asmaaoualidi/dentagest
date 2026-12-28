package com.dentagest.repository.jdbcMySql;

import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.RendezVousLectureRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de RendezVousLectureRepo : un seul SELECT sur la table rendez_vous. */
public class RendezVousLectureRepoImpl implements RendezVousLectureRepo {

    private static final String SELECT_PAR_PATIENT =
            "SELECT r.id, r.date_heure, r.motif, r.statut, u.nom, u.prenom"
            + " FROM rendez_vous r JOIN `user` u ON u.id = r.medecin_id"
            + " WHERE r.patient_id = ? ORDER BY r.date_heure DESC";

    private final Connection connection;

    public RendezVousLectureRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<RendezVousDossierDto> findByPatient(Long idPatient) {
        List<RendezVousDossierDto> rendezVous = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_PAR_PATIENT)) {
            ps.setLong(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rendezVous.add(new RendezVousDossierDto(
                            rs.getLong("id"),
                            rs.getTimestamp("date_heure").toLocalDateTime(),
                            rs.getString("motif"),
                            rs.getString("statut"),
                            "Dr " + rs.getString("nom") + " " + rs.getString("prenom")));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des rendez-vous du patient", e);
        }
        return rendezVous;
    }
}
