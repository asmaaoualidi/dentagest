package com.dentagest.service.impl;

import com.dentagest.service.api.DossierLookup;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DossierLookupJdbc implements DossierLookup {

    private final Connection connection;

    public DossierLookupJdbc(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Long idDossierDuPatient(Long idPatient) {
        if (idPatient == null) {
            return null;
        }
        try {
            Long id = chercher(idPatient);
            return id != null ? id : creer(idPatient);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la lecture du dossier médical du patient " + idPatient, e);
        }
    }

    private Long chercher(Long idPatient) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT id FROM dossiermedical WHERE patient_id = ?")) {
            ps.setLong(1, idPatient);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    private Long creer(Long idPatient) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO dossiermedical (patient_id, date_creation) VALUES (?, CURRENT_DATE)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, idPatient);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }
}