package com.dentagest.dto.soins;

import domain.Act;
import java.sql.*;
import java.util.*;

public class ActDto {

    public int insert(Act a) throws SQLException {
        String sql = "INSERT INTO Act (nom, prix_base) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNom());
            ps.setBigDecimal(2, a.getPrixBase());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { a.setId(rs.getInt(1)); }
            }
            return a.getId();
        }
    }

    public void update(Act a) throws SQLException {
        String sql = "UPDATE Act SET nom = ?, prix_base = ? WHERE id_act = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNom());
            ps.setBigDecimal(2, a.getPrixBase());
            ps.setInt(3, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Act WHERE id_act = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Act findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Act WHERE id_act = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Act> findAll() throws SQLException {
        List<Act> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Act ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(map(rs)); }
        }
        return list;
    }

    private Act map(ResultSet rs) throws SQLException {
        Act a = new Act();
        a.setId(rs.getInt("id_act"));
        a.setNom(rs.getString("nom"));
        a.setPrixBase(rs.getBigDecimal("prix_base"));
        return a;
    }
}
