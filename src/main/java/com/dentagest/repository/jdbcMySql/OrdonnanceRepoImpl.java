package com.dentagest.repository.jdbcMySql;
import com.dentagest.domain.Ordonnance;
import com.dentagest.domain.Prescription;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.OrdonnanceRepo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de OrdonnanceRepo (tables ordonnance et prescription). */
public class OrdonnanceRepoImpl implements OrdonnanceRepo {

    private static final String SELECT = "SELECT id, consultation_id, dateOrdonnance FROM ordonnance";

    private final Connection connection;

    public OrdonnanceRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Ordonnance> findAll() {
        return avecPrescriptions(lireListe(SELECT + " ORDER BY dateOrdonnance DESC, id DESC"));
    }

    @Override
    public Ordonnance findById(Long id) {
        List<Ordonnance> resultat = avecPrescriptions(lireListe(SELECT + " WHERE id = ?", id));
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<Ordonnance> findByConsultation(Long idConsultation) {
        return avecPrescriptions(lireListe(SELECT + " WHERE consultation_id = ? ORDER BY id", idConsultation));
    }

    @Override
    public List<Ordonnance> findByDossier(Long idDossier) {
        String sql = "SELECT o.id, o.consultation_id, o.dateOrdonnance FROM ordonnance o "
                + "JOIN consultation c ON c.id = o.consultation_id WHERE c.dossier_id = ? "
                + "ORDER BY o.dateOrdonnance DESC, o.id DESC";
        return avecPrescriptions(lireListe(sql, idDossier));
    }

    /** Enregistre l'en-tête seulement : les prescriptions s'ajoutent avec ajouterPrescription. */
    @Override
    public Ordonnance save(Ordonnance o) {
        String sql = "INSERT INTO ordonnance (consultation_id, dateOrdonnance) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, o.getIdConsultation());
            ps.setDate(2, Date.valueOf(o.getDateOrdonnance()));
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    o.setIdOrdonnance(cles.getLong(1));
                }
            }
            return o;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de l'ordonnance", e);
        }
    }

    @Override
    public boolean update(Ordonnance o) {
        String sql = "UPDATE ordonnance SET dateOrdonnance = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(o.getDateOrdonnance()));
            ps.setLong(2, o.getIdOrdonnance());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification de l'ordonnance " + o.getIdOrdonnance(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM ordonnance WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression de l'ordonnance " + id, e);
        }
    }
    @Override
    public boolean delete(Ordonnance element) {
        if (element == null || element.getIdOrdonnance() == null) {
            return false;
        }
        return deleteById(element.getIdOrdonnance());
    }

    @Override
    public Prescription ajouterPrescription(Prescription p) {
        String sql = "INSERT INTO prescription (ordonnance_id, medicament_id, quantite, posologie) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getIdOrdonnance());
            ps.setLong(2, p.getIdMedicament());
            ps.setInt(3, p.getQuantite());
            ps.setString(4, p.getPosologie());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    p.setIdPrescription(cles.getLong(1));
                }
            }
            return p;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de la prescription", e);
        }
    }

    @Override
    public List<Prescription> findPrescriptions(Long idOrdonnance) {
        String sql = "SELECT p.id, p.ordonnance_id, p.medicament_id, m.nom AS nomMedicament, p.quantite, p.posologie "
                + "FROM prescription p JOIN medicament m ON m.id = p.medicament_id "
                + "WHERE p.ordonnance_id = ? ORDER BY p.id";
        List<Prescription> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idOrdonnance);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prescription p = new Prescription();
                    p.setIdPrescription(rs.getLong("id"));
                    p.setIdOrdonnance(rs.getLong("ordonnance_id"));
                    p.setIdMedicament(rs.getLong("medicament_id"));
                    p.setNomMedicament(rs.getString("nomMedicament"));
                    p.setQuantite(rs.getInt("quantite"));
                    p.setPosologie(rs.getString("posologie"));
                    liste.add(p);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des prescriptions de l'ordonnance " + idOrdonnance, e);
        }
        return liste;
    }

    private List<Ordonnance> avecPrescriptions(List<Ordonnance> ordonnances) {
        for (Ordonnance o : ordonnances) {
            o.setPrescriptions(findPrescriptions(o.getIdOrdonnance()));
        }
        return ordonnances;
    }

    private List<Ordonnance> lireListe(String sql, Object... parametres) {
        List<Ordonnance> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ordonnance o = new Ordonnance();
                    o.setIdOrdonnance(rs.getLong("id"));
                    o.setIdConsultation(rs.getLong("consultation_id"));
                    Date date = rs.getDate("dateOrdonnance");
                    o.setDateOrdonnance(date == null ? null : date.toLocalDate());
                    liste.add(o);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des ordonnances", e);
        }
        return liste;
    }
}
