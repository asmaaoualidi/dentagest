package com.dentagest.dto.soins;

import domain.Medicament;
import java.sql.*;
import java.util.*;

public class MedicamentDto {

    public int insert(Medicament m) throws SQLException {
        String sql = "INSERT INTO Medicament (nom, forme, dosage) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getForme());
            ps.setString(3, m.getDosage());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { m.setId(rs.getInt(1)); }
            }
            return m.getId();
        }
    }

    public void update(Medicament m) throws SQLException {
        String sql = "UPDATE Medicament SET nom = ?, forme = ?, dosage = ? WHERE id_medicament = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getForme());
            ps.setString(3, m.getDosage());
            ps.setInt(4, m.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Medicament WHERE id_medicament = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Sert a la regle RG-12 : suppression refusee si le medicament est prescrit. */
    public boolean isUsed(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM Prescription WHERE id_medicament = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    public Medicament findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Medicament WHERE id_medicament = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Medicament> findAll() throws SQLException {
        List<Medicament> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Medicament ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(map(rs)); }
        }
        return list;
    }

    private Medicament map(ResultSet rs) throws SQLException {
        Medicament m = new Medicament();
        m.setId(rs.getInt("id_medicament"));
        m.setNom(rs.getString("nom"));
        m.setForme(rs.getString("forme"));
        m.setDosage(rs.getString("dosage"));
        return m;
    }
}
