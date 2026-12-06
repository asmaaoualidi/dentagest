package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Certificat;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.CertificatRepo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de CertificatRepo (table certificat). */
public class CertificatRepoImpl implements CertificatRepo {

    private static final String SELECT =
            "SELECT id, consultation_id, dateCertificat, dureeRepos, contenu FROM certificat";

    private final Connection connection;

    public CertificatRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Certificat> findAll() {
        return lireListe(SELECT + " ORDER BY dateCertificat DESC, id DESC");
    }

    @Override
    public Certificat findById(Long id) {
        List<Certificat> resultat = lireListe(SELECT + " WHERE id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<Certificat> findByConsultation(Long idConsultation) {
        return lireListe(SELECT + " WHERE consultation_id = ? ORDER BY id", idConsultation);
    }

    @Override
    public List<Certificat> findByDossier(Long idDossier) {
        String sql = "SELECT ce.id, ce.consultation_id, ce.dateCertificat, ce.dureeRepos, ce.contenu "
                + "FROM certificat ce JOIN consultation c ON c.id = ce.consultation_id "
                + "WHERE c.dossier_id = ? ORDER BY ce.dateCertificat DESC, ce.id DESC";
        return lireListe(sql, idDossier);
    }

    @Override
    public Certificat save(Certificat ce) {
        String sql = "INSERT INTO certificat (consultation_id, dateCertificat, dureeRepos, contenu) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplirParametres(ps, ce);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    ce.setIdCertificat(cles.getLong(1));
                }
            }
            return ce;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant l'ajout du certificat", e);
        }
    }

    @Override
    public boolean update(Certificat ce) {
        String sql = "UPDATE certificat SET consultation_id = ?, dateCertificat = ?, dureeRepos = ?, contenu = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplirParametres(ps, ce);
            ps.setLong(5, ce.getIdCertificat());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la modification du certificat " + ce.getIdCertificat(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM certificat WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la suppression du certificat " + id, e);
        }
    }

    @Override
    public boolean delete(Certificat element) {
        if (element == null || element.getIdCertificat() == null) {
            return false;
        }
        return deleteById(element.getIdCertificat());
    }

    private void remplirParametres(PreparedStatement ps, Certificat ce) throws SQLException {
        ps.setLong(1, ce.getIdConsultation());
        ps.setDate(2, Date.valueOf(ce.getDateCertificat()));
        ps.setInt(3, ce.getDureeRepos());
        ps.setString(4, ce.getContenu());
    }

    private List<Certificat> lireListe(String sql, Object... parametres) {
        List<Certificat> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Certificat ce = new Certificat();
                    ce.setIdCertificat(rs.getLong("id"));
                    ce.setIdConsultation(rs.getLong("consultation_id"));
                    Date date = rs.getDate("dateCertificat");
                    ce.setDateCertificat(date == null ? null : date.toLocalDate());
                    ce.setDureeRepos(rs.getInt("dureeRepos"));
                    ce.setContenu(rs.getString("contenu"));
                    liste.add(ce);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des certificats", e);
        }
        return liste;
    }
}