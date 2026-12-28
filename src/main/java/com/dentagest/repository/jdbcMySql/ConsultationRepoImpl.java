package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Consultation;
import com.dentagest.domain.ConsultationActe;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.ConsultationRepo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de ConsultationRepo (tables consultation et consultation_acte). */
public class ConsultationRepoImpl implements ConsultationRepo {

    private static final String SELECT =
            "SELECT id, dossier_id, medecin_id, dateConsultation, diagnostic, remarque, total FROM consultation";

    private final Connection connection;

    public ConsultationRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Consultation> findAll() {
        return avecActes(lireListe(SELECT + " ORDER BY dateConsultation DESC, id DESC"));
    }

    @Override
    public Consultation findById(Long id) {
        List<Consultation> resultat = avecActes(lireListe(SELECT + " WHERE id = ?", id));
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<Consultation> findByDossier(Long idDossier) {
        return avecActes(lireListe(
                SELECT + " WHERE dossier_id = ? ORDER BY dateConsultation DESC, id DESC", idDossier));
    }

    /** Le total démarre à 0 : il est calculé à partir des actes (BF-17). */
    @Override
    public Consultation save(Consultation c) {
        String sql = "INSERT INTO consultation (dossier_id, medecin_id, dateConsultation, diagnostic, remarque, total) "
                + "VALUES (?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getIdDossier());
            ps.setLong(2, c.getIdMedecin());
            ps.setDate(3, Date.valueOf(c.getDateConsultation()));
            ps.setString(4, c.getDiagnostic());
            ps.setString(5, c.getRemarque());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    c.setIdConsultation(cles.getLong(1));
                }
            }
            c.setTotal(BigDecimal.ZERO);
            return c;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de la consultation", e);
        }
    }

    @Override
    public boolean update(Consultation c) {
        String sql = "UPDATE consultation SET dateConsultation = ?, diagnostic = ?, remarque = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(c.getDateConsultation()));
            ps.setString(2, c.getDiagnostic());
            ps.setString(3, c.getRemarque());
            ps.setLong(4, c.getIdConsultation());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification de la consultation " + c.getIdConsultation(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM consultation WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression de la consultation " + id, e);
        }
    }

    @Override
    public boolean delete(Consultation element) {
        if (element == null || element.getIdConsultation() == null) {
            return false;
        }
        return deleteById(element.getIdConsultation());
    }

    @Override
    public ConsultationActe ajouterActe(ConsultationActe a) {
        String sql = "INSERT INTO consultation_acte (consultation_id, act_id, numeroDent, prixApplique) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getIdConsultation());
            ps.setLong(2, a.getIdAct());
            ps.setString(3, a.getNumeroDent());
            ps.setBigDecimal(4, a.getPrixApplique());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    a.setIdConsultationActe(cles.getLong(1));
                }
            }
            return a;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout de l'acte à la consultation", e);
        }
    }

    @Override
    public boolean supprimerActe(Long idConsultationActe) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM consultation_acte WHERE id = ?")) {
            ps.setLong(1, idConsultationActe);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression de l'acte " + idConsultationActe, e);
        }
    }

    @Override
    public List<ConsultationActe> findActes(Long idConsultation) {
        String sql = "SELECT ca.id, ca.consultation_id, ca.act_id, a.nom AS nomAct, ca.numeroDent, ca.prixApplique "
                + "FROM consultation_acte ca JOIN act a ON a.id = ca.act_id "
                + "WHERE ca.consultation_id = ? ORDER BY ca.id";
        List<ConsultationActe> actes = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ConsultationActe a = new ConsultationActe();
                    a.setIdConsultationActe(rs.getLong("id"));
                    a.setIdConsultation(rs.getLong("consultation_id"));
                    a.setIdAct(rs.getLong("act_id"));
                    a.setNomAct(rs.getString("nomAct"));
                    a.setNumeroDent(rs.getString("numeroDent"));
                    a.setPrixApplique(rs.getBigDecimal("prixApplique"));
                    actes.add(a);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des actes de la consultation " + idConsultation, e);
        }
        return actes;
    }

    @Override
    public BigDecimal recalculerTotal(Long idConsultation) {
        String maj = "UPDATE consultation SET total = "
                + "(SELECT COALESCE(SUM(prixApplique), 0) FROM consultation_acte WHERE consultation_id = ?) "
                + "WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(maj)) {
            ps.setLong(1, idConsultation);
            ps.setLong(2, idConsultation);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le recalcul du total de la consultation " + idConsultation, e);
        }
        try (PreparedStatement ps = connection.prepareStatement("SELECT total FROM consultation WHERE id = ?")) {
            ps.setLong(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du total de la consultation " + idConsultation, e);
        }
    }
    @Override
    public String nomMedecin(Long idConsultation) {
        String sql = "SELECT u.prenom, u.nom FROM consultation c JOIN `user` u ON u.id = c.medecin_id WHERE c.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("prenom") + " " + rs.getString("nom") : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture du médecin de la consultation " + idConsultation, e);
        }
    }

    private List<Consultation> avecActes(List<Consultation> consultations) {
        for (Consultation c : consultations) {
            c.setActes(findActes(c.getIdConsultation()));
        }
        return consultations;
    }

    private List<Consultation> lireListe(String sql, Object... parametres) {
        List<Consultation> consultations = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Consultation c = new Consultation();
                    c.setIdConsultation(rs.getLong("id"));
                    c.setIdDossier(rs.getLong("dossier_id"));
                    c.setIdMedecin(rs.getLong("medecin_id"));
                    Date date = rs.getDate("dateConsultation");
                    c.setDateConsultation(date == null ? null : date.toLocalDate());
                    c.setDiagnostic(rs.getString("diagnostic"));
                    c.setRemarque(rs.getString("remarque"));
                    c.setTotal(rs.getBigDecimal("total"));
                    consultations.add(c);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des consultations", e);
        }
        return consultations;
    }

    @Override
    public boolean estTerminee(Long idConsultation) {
        String sql = "SELECT terminee FROM consultation WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture de la consultation " + idConsultation, e);
        }
    }

    @Override
    public void terminer(Long idConsultation) {
        String sql = "UPDATE consultation SET terminee = TRUE WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, idConsultation);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la clôture de la consultation " + idConsultation, e);
        }
    }
}