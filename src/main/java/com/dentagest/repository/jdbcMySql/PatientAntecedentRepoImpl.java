package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Antecedent;
import com.dentagest.domain.CategorieAntecedent;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.PatientAntecedentRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de PatientAntecedentRepo (table de jointure patient_antecedent). */
public class PatientAntecedentRepoImpl implements PatientAntecedentRepo {

    private final Connection connection;

    public PatientAntecedentRepoImpl(Connection connection) {
        this.connection = connection;
    }

    /** Jointure : on part de la table de jointure pour retrouver le nom et la catégorie de chaque antécédent. */
    @Override
    public List<Antecedent> findAntecedentsDuPatient(Long idPatient) {
        String sql = "SELECT a.id, a.nom, a.categorie FROM patient_antecedent pa "
                + "JOIN antecedent a ON a.id = pa.antecedent_id "
                + "WHERE pa.patient_id = ? ORDER BY a.categorie, a.nom";
        List<Antecedent> antecedents = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    antecedents.add(new Antecedent(rs.getLong("id"), rs.getString("nom"),
                            CategorieAntecedent.valueOf(rs.getString("categorie"))));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des antécédents du patient " + idPatient, e);
        }
        return antecedents;
    }

    @Override
    public boolean existe(Long idPatient, Long idAntecedent) {
        String sql = "SELECT COUNT(*) FROM patient_antecedent WHERE patient_id = ? AND antecedent_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idPatient);
            ps.setLong(2, idAntecedent);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification de l'antécédent du patient", e);
        }
    }

    @Override
    public void ajouter(Long idPatient, Long idAntecedent) {
        String sql = "INSERT INTO patient_antecedent (patient_id, antecedent_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idPatient);
            ps.setLong(2, idAntecedent);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de l'antécédent au patient", e);
        }
    }

    @Override
    public boolean retirer(Long idPatient, Long idAntecedent) {
        String sql = "DELETE FROM patient_antecedent WHERE patient_id = ? AND antecedent_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idPatient);
            ps.setLong(2, idAntecedent);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le retrait de l'antécédent du patient", e);
        }
    }

    @Override
    public int compterPatients(Long idAntecedent) {
        String sql = "SELECT COUNT(*) FROM patient_antecedent WHERE antecedent_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idAntecedent);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le comptage des patients de l'antécédent", e);
        }
    }
}
