package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.JetonConnexion;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.JetonConnexionRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/** Implémentation JDBC de JetonConnexionRepo (table jeton_connexion). */
public class JetonConnexionRepoImpl implements JetonConnexionRepo {

    private final Connection connection;

    public JetonConnexionRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public JetonConnexion save(JetonConnexion jeton) {
        String sql = "INSERT INTO jeton_connexion (user_id, jeton_hache, date_expiration) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, jeton.getIdUser());
            ps.setString(2, jeton.getJetonHache());
            ps.setTimestamp(3, Timestamp.valueOf(jeton.getDateExpiration()));
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    jeton.setIdJeton(cles.getLong(1));
                }
            }
            return jeton;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'enregistrement du jeton de connexion", e);
        }
    }

    @Override
    public JetonConnexion findValide(String jetonHache) {
        // date_expiration > NOW() : un jeton expiré est ignoré, comme s'il n'existait pas.
        String sql = "SELECT id, user_id, jeton_hache, date_expiration FROM jeton_connexion "
                + "WHERE jeton_hache = ? AND date_expiration > NOW()";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jetonHache);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new JetonConnexion(rs.getLong("id"), rs.getLong("user_id"),
                        rs.getString("jeton_hache"), rs.getTimestamp("date_expiration").toLocalDateTime());
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du jeton de connexion", e);
        }
    }

    @Override
    public void deleteByHash(String jetonHache) {
        String sql = "DELETE FROM jeton_connexion WHERE jeton_hache = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jetonHache);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du jeton de connexion", e);
        }
    }

    @Override
    public void deleteByUser(Long idUser) {
        String sql = "DELETE FROM jeton_connexion WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idUser);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression des jetons du compte", e);
        }
    }

    @Override
    public void deleteByUserSauf(Long idUser, String jetonHacheGarde) {
        String sql = "DELETE FROM jeton_connexion WHERE user_id = ? AND jeton_hache <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idUser);
            ps.setString(2, jetonHacheGarde);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression des jetons des autres postes", e);
        }
    }

    @Override
    public void deleteExpires() {
        String sql = "DELETE FROM jeton_connexion WHERE date_expiration <= NOW()";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression des jetons expirés", e);
        }
    }
}
