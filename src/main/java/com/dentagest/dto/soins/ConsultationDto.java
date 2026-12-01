package com.dentagest.dto.soins;

import domain.Consultation;
import domain.ConsultationActe;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/**
 * DAO des consultations et de leurs actes.
 * Les methodes avec Connection permettent au service de grouper plusieurs
 * operations dans une seule transaction (ajout d'acte + recalcul du total).
 */
public class ConsultationDto {

    public int insert(Consultation co) throws SQLException {
        String sql = "INSERT INTO Consultation (id_dossier, id_medecin, date_consultation, diagnostic, remarque, total) "
                + "VALUES (?, ?, ?, ?, ?, 0)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, co.getIdDossier());
            ps.setInt(2, co.getIdMedecin());
            ps.setDate(3, java.sql.Date.valueOf(co.getDate()));
            ps.setString(4, co.getDiagnostic());
            ps.setString(5, co.getRemarque());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { co.setId(rs.getInt(1)); }
            }
            return co.getId();
        }
    }

    public void update(Consultation co) throws SQLException {
        String sql = "UPDATE Consultation SET date_consultation = ?, diagnostic = ?, remarque = ? WHERE id_consultation = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(co.getDate()));
            ps.setString(2, co.getDiagnostic());
            ps.setString(3, co.getRemarque());
            ps.setInt(4, co.getId());
            ps.executeUpdate();
        }
    }

    public Consultation findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Consultation WHERE id_consultation = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { return null; }
                Consultation co = map(rs);
                co.setActes(findActes(c, id));
                return co;
            }
        }
    }

    /** Lecture par dossier : utilisee par Mohamed pour le dossier medical complet (BF-10). */
    public List<Consultation> findByDossier(int idDossier) throws SQLException {
        List<Consultation> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM Consultation WHERE id_dossier = ? ORDER BY date_consultation DESC, id_consultation DESC")) {
            ps.setInt(1, idDossier);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Consultation co = map(rs);
                    co.setActes(findActes(c, co.getId()));
                    list.add(co);
                }
            }
        }
        return list;
    }

    // ----- Actes de la consultation -----

    public int insertActe(Connection c, ConsultationActe ca) throws SQLException {
        String sql = "INSERT INTO ConsultationActe (id_consultation, id_act, numero_dent, prix_applique) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ca.getIdConsultation());
            ps.setInt(2, ca.getIdAct());
            ps.setString(3, ca.getNumeroDent());
            ps.setBigDecimal(4, ca.getPrixApplique());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { ca.setId(rs.getInt(1)); }
            }
            return ca.getId();
        }
    }

    public void deleteActe(Connection c, int idConsultationActe) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM ConsultationActe WHERE id_consultation_acte = ?")) {
            ps.setInt(1, idConsultationActe);
            ps.executeUpdate();
        }
    }

    /** Recalcule le total = somme des prix appliques (BF-17). */
    public BigDecimal recalculerTotal(Connection c, int idConsultation) throws SQLException {
        String sql = "UPDATE Consultation SET total = "
                + "(SELECT COALESCE(SUM(prix_applique), 0) FROM ConsultationActe WHERE id_consultation = ?) "
                + "WHERE id_consultation = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            ps.setInt(2, idConsultation);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT total FROM Consultation WHERE id_consultation = ?")) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }

    public List<ConsultationActe> findActes(Connection c, int idConsultation) throws SQLException {
        List<ConsultationActe> list = new ArrayList<>();
        String sql = "SELECT ca.*, a.nom AS nom_act FROM ConsultationActe ca "
                + "JOIN Act a ON a.id_act = ca.id_act WHERE ca.id_consultation = ? ORDER BY ca.id_consultation_acte";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ConsultationActe ca = new ConsultationActe();
                    ca.setId(rs.getInt("id_consultation_acte"));
                    ca.setIdConsultation(rs.getInt("id_consultation"));
                    ca.setIdAct(rs.getInt("id_act"));
                    ca.setNomAct(rs.getString("nom_act"));
                    ca.setNumeroDent(rs.getString("numero_dent"));
                    ca.setPrixApplique(rs.getBigDecimal("prix_applique"));
                    list.add(ca);
                }
            }
        }
        return list;
    }

    private Consultation map(ResultSet rs) throws SQLException {
        Consultation co = new Consultation();
        co.setId(rs.getInt("id_consultation"));
        co.setIdDossier(rs.getInt("id_dossier"));
        co.setIdMedecin(rs.getInt("id_medecin"));
        co.setDate(rs.getDate("date_consultation").toLocalDate());
        co.setDiagnostic(rs.getString("diagnostic"));
        co.setRemarque(rs.getString("remarque"));
        co.setTotal(rs.getBigDecimal("total"));
        return co;
    }
}
