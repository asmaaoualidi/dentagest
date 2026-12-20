package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Patient;
import com.dentagest.domain.Sexe;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.PatientRepo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de PatientRepo (table patient). */
public class PatientRepoImpl implements PatientRepo {

    private static final String SELECT =
            "SELECT id, cin, nom, prenom, dateNaissance, sexe, telephone, adresse FROM patient";

    private final Connection connection;

    public PatientRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Patient> findAll() {
        return lireListe(SELECT + " ORDER BY nom, prenom");
    }

    @Override
    public Patient findById(Long id) {
        List<Patient> resultat = lireListe(SELECT + " WHERE id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    /**
     * CA-07 : une recherche par CIN, nom ou prénom retrouve la fiche.
     * Un index sur ces colonnes (voir schema.sql) garde la recherche rapide (BNF-04).
     */
    @Override
    public List<Patient> rechercher(String motCle) {
        String motif = "%" + (motCle == null ? "" : motCle.trim().toLowerCase()) + "%";
        String sql = SELECT
                + " WHERE LOWER(cin) LIKE ? OR LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ?"
                + " ORDER BY nom, prenom";
        return lireListe(sql, motif, motif, motif);
    }

    @Override
    public int compter(String motCle) {
        String motif = motif(motCle);
        String sql = "SELECT COUNT(*) FROM patient WHERE LOWER(cin) LIKE ? OR LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le comptage des patients", e);
        }
    }

    @Override
    public List<Patient> rechercherPage(String motCle, int debut, int taille) {
        String motif = motif(motCle);
        String sql = SELECT
                + " WHERE LOWER(cin) LIKE ? OR LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ?"
                + " ORDER BY nom, prenom LIMIT ? OFFSET ?";
        return lireListe(sql, motif, motif, motif, taille, debut);
    }

    /** « el amrani » devient « %el amrani% » : le mot peut être n'importe où dans la colonne. */
    private static String motif(String motCle) {
        return "%" + (motCle == null ? "" : motCle.trim().toLowerCase()) + "%";
    }

    @Override
    public boolean existsByCin(String cin, Long idExclu) {
        String sql = "SELECT 1 FROM patient WHERE UPPER(cin) = UPPER(?) AND id <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cin);
            ps.setLong(2, idExclu == null ? -1L : idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la vérification du CIN", e);
        }
    }

    @Override
    public Patient save(Patient patient) {
        String sql = "INSERT INTO patient (cin, nom, prenom, dateNaissance, sexe, telephone, adresse) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplirParametres(ps, patient);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    patient.setIdPatient(cles.getLong(1));
                }
            }
            return patient;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout du patient", e);
        }
    }

    @Override
    public boolean update(Patient patient) {
        String sql = "UPDATE patient SET cin = ?, nom = ?, prenom = ?, dateNaissance = ?, sexe = ?, "
                + "telephone = ?, adresse = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplirParametres(ps, patient);
            ps.setLong(8, patient.getIdPatient());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification du patient " + patient.getIdPatient(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM patient WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du patient " + id, e);
        }
    }

    @Override
    public boolean delete(Patient element) {
        if (element == null || element.getIdPatient() == null) {
            return false;
        }
        return deleteById(element.getIdPatient());
    }

    private void remplirParametres(PreparedStatement ps, Patient patient) throws SQLException {
        ps.setString(1, patient.getCin());
        ps.setString(2, patient.getNom());
        ps.setString(3, patient.getPrenom());
        ps.setDate(4, Date.valueOf(patient.getDateNaissance()));
        ps.setString(5, patient.getSexe().name());
        ps.setString(6, patient.getTelephone());
        ps.setString(7, patient.getAdresse());
    }

    private List<Patient> lireListe(String sql, Object... parametres) {
        List<Patient> patients = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    patients.add(versPatient(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des patients", e);
        }
        return patients;
    }

    private Patient versPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setIdPatient(rs.getLong("id"));
        patient.setCin(rs.getString("cin"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        Date date = rs.getDate("dateNaissance");
        patient.setDateNaissance(date == null ? null : date.toLocalDate());
        String sexe = rs.getString("sexe");
        patient.setSexe(sexe == null ? null : Sexe.valueOf(sexe));
        patient.setTelephone(rs.getString("telephone"));
        patient.setAdresse(rs.getString("adresse"));
        return patient;
    }
}
