package com.dentagest.repository.jdbcMySql;


import com.dentagest.domain.Depense;
import com.dentagest.domain.ModePaiement;
import com.dentagest.repository.api.DepenseRepo;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class DepenseRepoImpl extends BaseRepo implements DepenseRepo {

    private static final String COLS = "id, dateDepense, montant, description, modePaiement, charge_id, caisse_id";

    private static Depense map(ResultSet rs) throws SQLException {
        return new Depense(rs.getLong("id"), rs.getDate("dateDepense").toLocalDate(), rs.getBigDecimal("montant"),
                rs.getString("description"), ModePaiement.valueOf(rs.getString("modePaiement")),
                rs.getLong("charge_id"), rs.getLong("caisse_id"));
    }

    @Override
    public List<Depense> findAll() {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Depense ORDER BY dateDepense DESC, id DESC",
                DepenseRepoImpl::map));
    }

    @Override
    public Depense findById(Long id) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Depense WHERE id = ?",
                DepenseRepoImpl::map, id).orElse(null));
    }

    @Override
    public Depense save(Depense d) {
        return sql(() -> {
            long id = Jdbc.insert(cx(), "INSERT INTO Depense (dateDepense, montant, description, modePaiement, "
                            + "charge_id, caisse_id) VALUES (?, ?, ?, ?, ?, ?)",
                    d.getDateDepense(), d.getMontant(), d.getDescription(), d.getModePaiement(),
                    d.getIdCharge(), d.getIdCaisse());
            return findById(id);
        });
    }

    @Override
    public boolean update(Depense d) {
        return false; // une dépense enregistrée ne se modifie pas
    }

    @Override
    public boolean delete(Depense d) {
        return false;
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }

    @Override
    public List<Depense> findByCharge(Long idCharge) {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Depense WHERE charge_id = ? "
                + "ORDER BY dateDepense DESC, id DESC", DepenseRepoImpl::map, idCharge));
    }

    /** Sorties de la caisse = somme des dépenses. */
    @Override
    public BigDecimal totalSorties(Long idCaisse) {
        return sql(() -> Jdbc.sum(cx(), "SELECT SUM(montant) FROM Depense WHERE caisse_id = ?", idCaisse));
    }
}
