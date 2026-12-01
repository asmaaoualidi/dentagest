package com.dentagest.dto.soins;

import domain.Certificat;
import java.sql.*;
import java.util.*;

public class CertificatDto {

    public int insert(Certificat ce) throws SQLException {
        String sql = "INSERT INTO Certificat (id_consultation, date_certificat, duree_repos, contenu) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ce.getIdConsultation());
            ps.setDate(2, java.sql.Date.valueOf(ce.getDate()));
            ps.setInt(3, ce.getDureeRepos());
            ps.setString(4, ce.getContenu());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { ce.setId(rs.getInt(1)); }
            }
            return ce.getId();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Certificat WHERE id_certificat = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Certificat findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Certificat WHERE id_certificat = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Certificat> findByConsultation(int idConsultation) throws SQLException {
        return query("SELECT * FROM Certificat WHERE id_consultation = ? ORDER BY id_certificat", idConsultation);
    }

    /** Lecture par dossier (pour le dossier medical complet de Mohamed). */
    public List<Certificat> findByDossier(int idDossier) throws SQLException {
        return query("SELECT ce.* FROM Certificat ce JOIN Consultation c ON c.id_consultation = ce.id_consultation "
                + "WHERE c.id_dossier = ? ORDER BY ce.date_certificat DESC, ce.id_certificat DESC", idDossier);
    }

    private List<Certificat> query(String sql, int param) throws SQLException {
        List<Certificat> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { list.add(map(rs)); }
            }
        }
        return list;
    }

    private Certificat map(ResultSet rs) throws SQLException {
        Certificat ce = new Certificat();
        ce.setId(rs.getInt("id_certificat"));
        ce.setIdConsultation(rs.getInt("id_consultation"));
        ce.setDate(rs.getDate("date_certificat").toLocalDate());
        ce.setDureeRepos(rs.getInt("duree_repos"));
        ce.setContenu(rs.getString("contenu"));
        return ce;
    }
}