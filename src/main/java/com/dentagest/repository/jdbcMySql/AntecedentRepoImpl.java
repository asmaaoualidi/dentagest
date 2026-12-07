package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Antecedent;
import com.dentagest.domain.CategorieAntecedent;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.AntecedentRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de AntecedentRepo (table antecedent). */
public class AntecedentRepoImpl implements AntecedentRepo {

    private static final String SELECT = "SELECT id, nom, categorie FROM antecedent";

    private final Connection connection;

    public AntecedentRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Antecedent> findAll() {
        List<Antecedent> antecedents = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(SELECT + " ORDER BY categorie, nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                antecedents.add(versAntecedent(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des antécédents", e);
        }
        return antecedents;
    }

    @Override
    public Antecedent findById(Long id) {
        try (PreparedStatement ps = connection.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? versAntecedent(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture de l'antécédent " + id, e);
        }
    }

    @Override
    public boolean existsByNom(String nom, Long idExclu) {
        // LOWER : « asthme » et « Asthme » sont le même antécédent.
        String sql = "SELECT COUNT(*) FROM antecedent WHERE LOWER(nom) = LOWER(?) AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setLong(2, idExclu == null ? -1 : idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification du nom de l'antécédent", e);
        }
    }

    @Override
    public Antecedent save(Antecedent antecedent) {
        String sql = "INSERT INTO antecedent (nom, categorie) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, antecedent.getNom());
            ps.setString(2, antecedent.getCategorie().name());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    antecedent.setIdAntecedent(cles.getLong(1));
                }
            }
            return antecedent;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de l'antécédent", e);
        }
    }

    @Override
    public boolean update(Antecedent antecedent) {
        String sql = "UPDATE antecedent SET nom = ?, categorie = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, antecedent.getNom());
            ps.setString(2, antecedent.getCategorie().name());
            ps.setLong(3, antecedent.getIdAntecedent());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification de l'antécédent", e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM antecedent WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression de l'antécédent " + id, e);
        }
    }

    @Override
    public boolean delete(Antecedent antecedent) {
        if (antecedent == null) {
            return false;
        }
        return deleteById(antecedent.getIdAntecedent());
    }

    private Antecedent versAntecedent(ResultSet rs) throws SQLException {
        return new Antecedent(rs.getLong("id"), rs.getString("nom"),
                CategorieAntecedent.valueOf(rs.getString("categorie")));
    }
}
