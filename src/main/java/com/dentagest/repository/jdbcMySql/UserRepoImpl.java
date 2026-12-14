package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Medecin;
import com.dentagest.domain.Role;
import com.dentagest.domain.StatutCompte;
import com.dentagest.domain.TypeRole;
import com.dentagest.domain.User;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.UserRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation JDBC de UserRepo.
 * « user » est un mot réservé dans certaines versions de MySQL : la table est écrite entre `backquotes`.
 */
public class UserRepoImpl implements UserRepo {

    /** Requête commune : le compte, son rôle et, s'il est médecin, ses informations de médecin. */
    private static final String SELECT = "SELECT u.id, u.nom, u.prenom, u.login, u.motDePasse, u.telephone, "
            + "u.statut, u.role_id, u.cabinet_id, r.nom AS role_nom, r.description AS role_description, "
            + "m.specialite, m.numeroOrdre "
            + "FROM `user` u "
            + "JOIN role r ON r.id = u.role_id "
            + "LEFT JOIN medecin m ON m.id = u.id";

    private final Connection connection;

    public UserRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<User> findAll() {
        return lireListe(SELECT + " ORDER BY u.nom, u.prenom");
    }

    @Override
    public User findById(Long id) {
        List<User> resultat = lireListe(SELECT + " WHERE u.id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public User findByLogin(String login) {
        List<User> resultat = lireListe(SELECT + " WHERE u.login = ?", login);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<User> rechercher(String motCle) {
        String motif = "%" + (motCle == null ? "" : motCle.trim().toLowerCase()) + "%";
        String sql = SELECT
                + " WHERE LOWER(u.nom) LIKE ? OR LOWER(u.prenom) LIKE ? OR LOWER(u.login) LIKE ?"
                + " ORDER BY u.nom, u.prenom";
        return lireListe(sql, motif, motif, motif);
    }

    @Override
    public List<User> findByStatut(StatutCompte statut) {
        return lireListe(SELECT + " WHERE u.statut = ? ORDER BY r.id, u.nom", statut.name());
    }

    @Override
    public List<User> findByRole(TypeRole role) {
        return lireListe(SELECT + " WHERE r.nom = ? ORDER BY u.nom, u.prenom", role.name());
    }

    @Override
    public boolean existsByLogin(String login, Long idExclu) {
        String sql = "SELECT 1 FROM `user` WHERE LOWER(login) = LOWER(?) AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, login);
            // -1 n'existe jamais : à la création, aucun compte n'est exclu.
            ps.setLong(2, idExclu == null ? -1L : idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification du login", e);
        }
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO `user` (nom, prenom, login, motDePasse, telephone, statut, role_id, cabinet_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getNom());
            ps.setString(2, user.getPrenom());
            ps.setString(3, user.getLogin());
            ps.setString(4, user.getMotDePasse());
            ps.setString(5, user.getTelephone());
            ps.setString(6, user.getStatut().name());
            ps.setLong(7, user.getRole().getIdRole());
            if (user.getIdCabinet() == null) {
                ps.setNull(8, Types.BIGINT);
            } else {
                ps.setLong(8, user.getIdCabinet());
            }
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    user.setIdUser(cles.getLong(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout du compte " + user.getLogin(), e);
        }
    }

    /** Modifie les informations du compte (le mot de passe a sa propre méthode). */
    @Override
    public boolean update(User user) {
        String sql = "UPDATE `user` SET nom = ?, prenom = ?, login = ?, telephone = ?, statut = ?, role_id = ?, "
                + "cabinet_id = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getNom());
            ps.setString(2, user.getPrenom());
            ps.setString(3, user.getLogin());
            ps.setString(4, user.getTelephone());
            ps.setString(5, user.getStatut().name());
            ps.setLong(6, user.getRole().getIdRole());
            if (user.getIdCabinet() == null) {
                ps.setNull(7, Types.BIGINT);
            } else {
                ps.setLong(7, user.getIdCabinet());
            }
            ps.setLong(8, user.getIdUser());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification du compte " + user.getIdUser(), e);
        }
    }

    @Override
    public boolean updateStatut(Long idUser, StatutCompte statut) {
        String sql = "UPDATE `user` SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setLong(2, idUser);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le changement de statut du compte " + idUser, e);
        }
    }

    @Override
    public boolean updateMotDePasse(Long idUser, String motDePasseHache) {
        String sql = "UPDATE `user` SET motDePasse = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, motDePasseHache);
            ps.setLong(2, idUser);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le changement de mot de passe du compte " + idUser, e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM `user` WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du compte " + id, e);
        }
    }

    @Override
    public boolean delete(User element) {
        if (element == null || element.getIdUser() == null) {
            return false;
        }
        return deleteById(element.getIdUser());
    }

    /** Exécute une requête SELECT avec ses paramètres (dans l'ordre des « ? ») et transforme chaque ligne. */
    private List<User> lireListe(String sql, Object... parametres) {
        List<User> users = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(versUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des comptes", e);
        }
        return users;
    }

    /** Crée un Medecin si la ligne medecin existe, sinon un User simple. */
    private User versUser(ResultSet rs) throws SQLException {
        User user;
        String numeroOrdre = rs.getString("numeroOrdre");
        if (numeroOrdre != null) {
            Medecin medecin = new Medecin();
            medecin.setSpecialite(rs.getString("specialite"));
            medecin.setNumeroOrdre(numeroOrdre);
            user = medecin;
        } else {
            user = new User();
        }
        user.setIdUser(rs.getLong("id"));
        user.setNom(rs.getString("nom"));
        user.setPrenom(rs.getString("prenom"));
        user.setLogin(rs.getString("login"));
        user.setMotDePasse(rs.getString("motDePasse"));
        user.setTelephone(rs.getString("telephone"));
        user.setStatut(StatutCompte.valueOf(rs.getString("statut")));
        long idCabinet = rs.getLong("cabinet_id");
        user.setIdCabinet(rs.wasNull() ? null : idCabinet);

        Role role = new Role();
        role.setIdRole(rs.getLong("role_id"));
        role.setNom(TypeRole.valueOf(rs.getString("role_nom")));
        role.setDescription(rs.getString("role_description"));
        user.setRole(role);
        return user;
    }
}
