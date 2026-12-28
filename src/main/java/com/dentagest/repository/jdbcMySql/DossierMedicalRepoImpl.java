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
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Implémentation JDBC de DossierMedicalRepo (table dossiermedical). */
public class DossierMedicalRepoImpl implements DossierMedicalRepo {

    private final Connection connection;

    public DossierMedicalRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public DossierMedical save(DossierMedical dossier) {
        String sql = "INSERT INTO dossiermedical (patient_id, date_creation, observations, cabinet_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, dossier.getIdPatient());
            ps.setDate(2, Date.valueOf(dossier.getDateCreation()));
            ps.setString(3, dossier.getObservations());
            ps.setLong(4, dossier.getIdCabinet());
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
    public DossierMedical findByPatient(Long idPatient) {
        if (idPatient == null) {
            return null;
        }
        String sql = "SELECT id, patient_id, date_creation, observations, medecin_id, cabinet_id "
                + "FROM dossiermedical WHERE patient_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                long idMedecin = rs.getLong("medecin_id");
                Long medecin = rs.wasNull() ? null : idMedecin; // colonne vide : pas de médecin traitant
                return new DossierMedical(rs.getLong("id"), rs.getLong("patient_id"),
                        rs.getDate("date_creation").toLocalDate(), rs.getString("observations"), medecin,
                        rs.getLong("cabinet_id"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du dossier du patient " + idPatient, e);
        }
    }

    @Override
    public void updateMedecinTraitant(Long idDossier, Long idMedecin) {
        String sql = "UPDATE dossiermedical SET medecin_id = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (idMedecin == null) {
                ps.setNull(1, Types.BIGINT);
            } else {
                ps.setLong(1, idMedecin);
            }
            ps.setLong(2, idDossier);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'enregistrement du médecin traitant", e);
        }
    }

    @Override
    public void updateObservations(Long idDossier, String observations) {
        String sql = "UPDATE dossiermedical SET observations = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, observations);
            ps.setLong(2, idDossier);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'enregistrement des observations", e);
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

    @Override
    public Map<Long, String> nomsMedecinsTraitants(List<Long> idsPatients) {
        Map<Long, String> noms = new HashMap<>();
        if (idsPatients == null || idsPatients.isEmpty()) {
            return noms;
        }
        // Un « ? » par patient : « IN (?, ?, ?) »
        StringBuilder marques = new StringBuilder();
        for (int i = 0; i < idsPatients.size(); i++) {
            marques.append(i == 0 ? "?" : ", ?");
        }
        String sql = "SELECT d.patient_id, u.nom, u.prenom FROM dossiermedical d "
                + "JOIN `user` u ON u.id = d.medecin_id WHERE d.patient_id IN (" + marques + ")";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < idsPatients.size(); i++) {
                ps.setLong(i + 1, idsPatients.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    noms.put(rs.getLong("patient_id"), "Dr " + rs.getString("nom") + " " + rs.getString("prenom"));
                }
            }
            return noms;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des médecins traitants", e);
        }
    }
}
