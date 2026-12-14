package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.DossierMedical;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.DossierMedicalRepo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Implémentation JDBC de DossierMedicalRepo (table dossiermedical). */
public class DossierMedicalRepoImpl implements DossierMedicalRepo {

    private final Connection connection;

    public DossierMedicalRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public DossierMedical save(DossierMedical dossier) {
        String sql = "INSERT INTO dossiermedical (patient_id, date_creation, observations) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, dossier.getIdPatient());
            ps.setDate(2, Date.valueOf(dossier.getDateCreation()));
            ps.setString(3, dossier.getObservations());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    dossier.setIdDossier(cles.getLong(1));
                }
            }
            return dossier;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la création du dossier médical", e);
        }
    }

    @Override
    public Long findIdByPatient(Long idPatient) {
        if (idPatient == null) {
            return null;
        }
        String sql = "SELECT id FROM dossiermedical WHERE patient_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("id") : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du dossier du patient " + idPatient, e);
        }
    }
}
