package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Medecin;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.MedecinRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Implémentation JDBC de MedecinRepo (table medecin, clé = id du compte). */
public class MedecinRepoImpl implements MedecinRepo {

    private final Connection connection;

    public MedecinRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Medecin medecin) {
        String sql = "INSERT INTO medecin (id, specialite, numeroOrdre) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecin.getIdUser());
            ps.setString(2, medecin.getSpecialite());
            ps.setString(3, medecin.getNumeroOrdre());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout des informations du médecin", e);
        }
    }

    @Override
    public boolean update(Medecin medecin) {
        String sql = "UPDATE medecin SET specialite = ?, numeroOrdre = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, medecin.getSpecialite());
            ps.setString(2, medecin.getNumeroOrdre());
            ps.setLong(3, medecin.getIdUser());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification des informations du médecin", e);
        }
    }

    @Override
    public boolean deleteById(Long idUser) {
        String sql = "DELETE FROM medecin WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idUser);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le retrait du rôle médecin", e);
        }
    }

    @Override
    public boolean existsById(Long idUser) {
        String sql = "SELECT 1 FROM medecin WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du médecin " + idUser, e);
        }
    }

    @Override
    public boolean existsByNumeroOrdre(String numeroOrdre, Long idExclu) {
        String sql = "SELECT 1 FROM medecin WHERE numeroOrdre = ? AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, numeroOrdre);
            ps.setLong(2, idExclu == null ? -1L : idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification du numéro d'ordre", e);
        }
    }
}
