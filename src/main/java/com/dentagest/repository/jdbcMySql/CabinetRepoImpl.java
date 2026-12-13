package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Cabinet;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.CabinetRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de CabinetRepo (table cabinet). */
public class CabinetRepoImpl implements CabinetRepo {

    private static final String SELECT = "SELECT id, nom, adresse, telephone, email, ice FROM cabinet";

    private final Connection connection;

    public CabinetRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Cabinet> findAll() {
        List<Cabinet> cabinets = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(SELECT + " ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cabinets.add(versCabinet(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des cabinets", e);
        }
        return cabinets;
    }

    @Override
    public boolean existsByIce(String ice, Long idExclu) {
        String sql = "SELECT COUNT(*) FROM cabinet WHERE ice = ? AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ice);
            ps.setLong(2, idExclu == null ? -1 : idExclu); // -1 : aucun cabinet n'a cet id
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification de l'ICE", e);
        }
    }

    @Override
    public Cabinet findById(Long id) {
        try (PreparedStatement ps = connection.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? versCabinet(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du cabinet " + id, e);
        }
    }

    @Override
    public Cabinet save(Cabinet cabinet) {
        String sql = "INSERT INTO cabinet (nom, adresse, telephone, email, ice) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplirParametres(ps, cabinet);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    cabinet.setIdCabinet(cles.getLong(1));
                }
            }
            return cabinet;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'enregistrement du cabinet", e);
        }
    }

    @Override
    public boolean update(Cabinet cabinet) {
        String sql = "UPDATE cabinet SET nom = ?, adresse = ?, telephone = ?, email = ?, ice = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplirParametres(ps, cabinet);
            ps.setLong(6, cabinet.getIdCabinet());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification du cabinet", e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM cabinet WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du cabinet " + id, e);
        }
    }

    @Override
    public boolean delete(Cabinet element) {
        if (element == null || element.getIdCabinet() == null) {
            return false;
        }
        return deleteById(element.getIdCabinet());
    }
    /** Les 5 premiers « ? » sont les mêmes pour INSERT et UPDATE. */
    private void remplirParametres(PreparedStatement ps, Cabinet cabinet) throws SQLException {
        ps.setString(1, cabinet.getNom());
        ps.setString(2, cabinet.getAdresse());
        ps.setString(3, cabinet.getTelephone());
        ps.setString(4, cabinet.getEmail());
        ps.setString(5, cabinet.getIce());
    }

    private Cabinet versCabinet(ResultSet rs) throws SQLException {
        Cabinet cabinet = new Cabinet();
        cabinet.setIdCabinet(rs.getLong("id"));
        cabinet.setNom(rs.getString("nom"));
        cabinet.setAdresse(rs.getString("adresse"));
        cabinet.setTelephone(rs.getString("telephone"));
        cabinet.setEmail(rs.getString("email"));
        cabinet.setIce(rs.getString("ice"));
        return cabinet;
    }
}
