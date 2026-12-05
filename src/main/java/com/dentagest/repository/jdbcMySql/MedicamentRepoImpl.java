package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Medicament;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.MedicamentRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de MedicamentRepo (table medicament). */
public class MedicamentRepoImpl implements MedicamentRepo {

    private static final String SELECT = "SELECT id, nom, forme, dosage FROM medicament";

    private final Connection connection;

    public MedicamentRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Medicament> findAll() {
        return lireListe(SELECT + " ORDER BY nom");
    }

    @Override
    public Medicament findById(Long id) {
        List<Medicament> resultat = lireListe(SELECT + " WHERE id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public boolean existsByNom(String nom, Long idExclu) {
        String sql = "SELECT 1 FROM medicament WHERE UPPER(nom) = UPPER(?) AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setLong(2, idExclu == null ? -1L : idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification du nom du médicament", e);
        }
    }

    @Override
    public boolean estUtilise(Long id) {
        String sql = "SELECT 1 FROM prescription WHERE medicament_id = ? LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification d'usage du médicament " + id, e);
        }
    }

    @Override
    public Medicament save(Medicament m) {
        String sql = "INSERT INTO medicament (nom, forme, dosage) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplirParametres(ps, m);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    m.setIdMedicament(cles.getLong(1));
                }
            }
            return m;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout du médicament", e);
        }
    }

    @Override
    public boolean update(Medicament m) {
        String sql = "UPDATE medicament SET nom = ?, forme = ?, dosage = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplirParametres(ps, m);
            ps.setLong(4, m.getIdMedicament());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification du médicament " + m.getIdMedicament(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM medicament WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du médicament " + id, e);
        }
    }

    @Override
    public boolean delete(Medicament element) {
        if (element == null || element.getIdMedicament() == null) {
            return false;
        }
        return deleteById(element.getIdMedicament());
    }

    private void remplirParametres(PreparedStatement ps, Medicament m) throws SQLException {
        ps.setString(1, m.getNom());
        ps.setString(2, m.getForme());
        ps.setString(3, m.getDosage());
    }

    private List<Medicament> lireListe(String sql, Object... parametres) {
        List<Medicament> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Medicament m = new Medicament();
                    m.setIdMedicament(rs.getLong("id"));
                    m.setNom(rs.getString("nom"));
                    m.setForme(rs.getString("forme"));
                    m.setDosage(rs.getString("dosage"));
                    liste.add(m);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des médicaments", e);
        }
        return liste;
    }
}