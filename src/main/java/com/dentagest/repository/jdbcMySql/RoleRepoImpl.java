package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Role;
import com.dentagest.domain.TypeRole;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.RoleRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de RoleRepo (table role). */
public class RoleRepoImpl implements RoleRepo {

    private static final String SELECT = "SELECT id, nom, description FROM role";

    private final Connection connection;

    public RoleRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Role> findAll() {
        List<Role> roles = new ArrayList<>();
        String sql = SELECT + " ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(versRole(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des rôles", e);
        }
        return roles;
    }

    @Override
    public Role findById(Long id) {
        String sql = SELECT + " WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return versRole(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du rôle " + id, e);
        }
    }

    @Override
    public Role findByNom(TypeRole nom) {
        String sql = SELECT + " WHERE nom = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nom.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return versRole(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du rôle " + nom, e);
        }
    }

    @Override
    public Role save(Role role) {
        String sql = "INSERT INTO role (nom, description) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.getNom().name());
            ps.setString(2, role.getDescription());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    role.setIdRole(cles.getLong(1));
                }
            }
            return role;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout du rôle", e);
        }
    }

    @Override
    public boolean update(Role role) {
        String sql = "UPDATE role SET nom = ?, description = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, role.getNom().name());
            ps.setString(2, role.getDescription());
            ps.setLong(3, role.getIdRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification du rôle", e);
        }
    }
    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM role WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du rôle " + id, e);
        }
    }

    @Override
    public boolean delete(Role element) {
        if (element == null || element.getIdRole() == null) {
            return false;
        }
        return deleteById(element.getIdRole());
    }

    /** Transforme la ligne courante du ResultSet en objet Role. */
    private Role versRole(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setIdRole(rs.getLong("id"));
        role.setNom(TypeRole.valueOf(rs.getString("nom")));
        role.setDescription(rs.getString("description"));
        return role;
    }
}
