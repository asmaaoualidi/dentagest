package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Act;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.ActRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de ActRepo (table act). */
public class ActRepoImpl implements ActRepo {

    private static final String SELECT = "SELECT id, nom, prixBase FROM act";

    private final Connection connection;

    public ActRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Act> findAll() {
        return lireListe(SELECT + " ORDER BY nom");
    }

    @Override
    public Act findById(Long id) {
        List<Act> resultat = lireListe(SELECT + " WHERE id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public boolean existsByNom(String nom, Long idExclu) {
        String sql = "SELECT 1 FROM act WHERE UPPER(nom) = UPPER(?) AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setLong(2, idExclu == null ? -1L : idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification du nom de l'acte", e);
        }
    }
    @Override
    public boolean estUtilise(Long id) {
        String sql = "SELECT 1 FROM consultation_acte WHERE act_id = ? LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification d'usage de l'acte " + id, e);
        }
    }
    @Override
    public Act save(Act act) {
        String sql = "INSERT INTO act (nom, prixBase) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, act.getNom());
            ps.setBigDecimal(2, act.getPrixBase());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    act.setIdAct(cles.getLong(1));
                }
            }
            return act;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de l'acte", e);
        }
    }

    @Override
    public boolean update(Act act) {
        String sql = "UPDATE act SET nom = ?, prixBase = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, act.getNom());
            ps.setBigDecimal(2, act.getPrixBase());
            ps.setLong(3, act.getIdAct());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification de l'acte " + act.getIdAct(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM act WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression de l'acte " + id, e);
        }
    }

    @Override
    public boolean delete(Act element) {
        if (element == null || element.getIdAct() == null) {
            return false;
        }
        return deleteById(element.getIdAct());
    }

    private List<Act> lireListe(String sql, Object... parametres) {
        List<Act> actes = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Act act = new Act();
                    act.setIdAct(rs.getLong("id"));
                    act.setNom(rs.getString("nom"));
                    act.setPrixBase(rs.getBigDecimal("prixBase"));
                    actes.add(act);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des actes", e);
        }
        return actes;
    }
}