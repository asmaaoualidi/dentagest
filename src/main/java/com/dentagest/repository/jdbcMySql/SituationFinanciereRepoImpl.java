package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.SituationFinanciere;
import com.dentagest.domain.StatutSituation;
import com.dentagest.repository.api.SituationFinanciereRepo;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SituationFinanciereRepoImpl extends BaseRepo implements SituationFinanciereRepo {

    private static final String COLS = "id, montantTotal, montantPaye, credit, statut, dossier_id";

    private static SituationFinanciere map(ResultSet rs) throws SQLException {
        return new SituationFinanciere(rs.getLong("id"), rs.getBigDecimal("montantTotal"),
                rs.getBigDecimal("montantPaye"), rs.getBigDecimal("credit"),
                StatutSituation.valueOf(rs.getString("statut")), rs.getLong("dossier_id"));
    }

    @Override
    public List<SituationFinanciere> findAll() {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM SituationFinanciere ORDER BY id",
                SituationFinanciereRepoImpl::map));
    }

    @Override
    public SituationFinanciere findById(Long id) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM SituationFinanciere WHERE id = ?",
                SituationFinanciereRepoImpl::map, id).orElse(null));
    }

    @Override
    public SituationFinanciere save(SituationFinanciere s) {
        return sql(() -> {
            long id = Jdbc.insert(cx(), "INSERT INTO SituationFinanciere (montantTotal, montantPaye, credit, "
                            + "statut, dossier_id) VALUES (?, ?, ?, ?, ?)",
                    s.getMontantTotal(), s.getMontantPaye(), s.getCredit(), s.getStatut(), s.getIdDossier());
            return findById(id);
        });
    }

    @Override
    public boolean update(SituationFinanciere s) {
        return sql(() -> Jdbc.update(cx(), "UPDATE SituationFinanciere SET montantTotal = ?, montantPaye = ?, "
                        + "credit = ?, statut = ? WHERE id = ?",
                s.getMontantTotal(), s.getMontantPaye(), s.getCredit(), s.getStatut(), s.getIdSituation()) > 0);
    }

    @Override
    public boolean delete(SituationFinanciere s) {
        return false;
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }

    @Override
    public SituationFinanciere findByDossier(Long idDossier) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM SituationFinanciere WHERE dossier_id = ?",
                SituationFinanciereRepoImpl::map, idDossier).orElse(null));
    }

    /** Une seule situation par dossier : créée à la première facture si elle n'existe pas. */
    @Override
    public SituationFinanciere findOrCreate(Long idDossier) {
        return sql(() -> {
            SituationFinanciere existante = findByDossier(idDossier);
            if (existante != null) {
                return existante;
            }
            long id = Jdbc.insert(cx(), "INSERT INTO SituationFinanciere (montantTotal, montantPaye, credit, "
                    + "statut, dossier_id) VALUES (0, 0, 0, ?, ?)", StatutSituation.SOLDEE, idDossier);
            return findById(id);
        });
    }

    @Override
    public void updateMontants(Long idSituation, BigDecimal total, BigDecimal paye, BigDecimal credit,
                               StatutSituation statut) {
        sql(() -> Jdbc.update(cx(), "UPDATE SituationFinanciere SET montantTotal = ?, montantPaye = ?, "
                + "credit = ?, statut = ? WHERE id = ?", total, paye, credit, statut, idSituation));
    }
}
