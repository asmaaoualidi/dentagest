package com.dentagest.dto.soins;

import domain.Ordonnance;
import domain.Prescription;
import java.sql.*;
import java.util.*;

/** Ordonnances et prescriptions. insert(Ordonnance) cree l'en-tete et ses prescriptions en une transaction. */
public class OrdonnanceDto {

    public int insert(Ordonnance o) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Ordonnance (id_consultation, date_ordonnance) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, o.getIdConsultation());
                    ps.setDate(2, java.sql.Date.valueOf(o.getDate()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) { o.setId(rs.getInt(1)); }
                    }
                }
                if (o.getPrescriptions() != null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO Prescription (id_ordonnance, id_medicament, quantite, posologie) VALUES (?, ?, ?, ?)")) {
                        for (Prescription p : o.getPrescriptions()) {
                            ps.setInt(1, o.getId());
                            ps.setInt(2, p.getIdMedicament());
                            ps.setInt(3, p.getQuantite());
                            ps.setString(4, p.getPosologie());
                            ps.executeUpdate();
                        }
                    }
                }
                c.commit();
                return o.getId();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Ordonnance WHERE id_ordonnance = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Ordonnance findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Ordonnance WHERE id_ordonnance = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { return null; }
                Ordonnance o = map(rs);
                o.setPrescriptions(findPrescriptions(c, id));
                return o;
            }
        }
    }

    public List<Ordonnance> findByConsultation(int idConsultation) throws SQLException {
        List<Ordonnance> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM Ordonnance WHERE id_consultation = ? ORDER BY id_ordonnance")) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ordonnance o = map(rs);
                    o.setPrescriptions(findPrescriptions(c, o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    /** Lecture par dossier (pour le dossier medical complet de Mohamed). */
    public List<Ordonnance> findByDossier(int idDossier) throws SQLException {
        List<Ordonnance> list = new ArrayList<>();
        String sql = "SELECT o.* FROM Ordonnance o JOIN Consultation c ON c.id_consultation = o.id_consultation "
                + "WHERE c.id_dossier = ? ORDER BY o.date_ordonnance DESC, o.id_ordonnance DESC";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idDossier);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ordonnance o = map(rs);
                    o.setPrescriptions(findPrescriptions(c, o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    private List<Prescription> findPrescriptions(Connection c, int idOrdonnance) throws SQLException {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT p.*, m.nom AS nom_med FROM Prescription p "
                + "JOIN Medicament m ON m.id_medicament = p.id_medicament WHERE p.id_ordonnance = ? ORDER BY p.id_prescription";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idOrdonnance);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prescription p = new Prescription();
                    p.setId(rs.getInt("id_prescription"));
                    p.setIdOrdonnance(idOrdonnance);
                    p.setIdMedicament(rs.getInt("id_medicament"));
                    p.setNomMedicament(rs.getString("nom_med"));
                    p.setQuantite(rs.getInt("quantite"));
                    p.setPosologie(rs.getString("posologie"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    private Ordonnance map(ResultSet rs) throws SQLException {
        Ordonnance o = new Ordonnance();
        o.setId(rs.getInt("id_ordonnance"));
        o.setIdConsultation(rs.getInt("id_consultation"));
        o.setDate(rs.getDate("date_ordonnance").toLocalDate());
        return o;
    }
}