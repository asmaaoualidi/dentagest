package com.dentagest.repository.jdbcMySql;


import com.dentagest.domain.Charge;
import com.dentagest.repository.api.ChargeRepo;
import com.dentagest.util.Jdbc;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ChargeRepoImpl extends BaseRepo implements ChargeRepo {

    private static final String COLS = "id, nom, type, montantPrevu, periodicite, cabinet_id";

    private static Charge map(ResultSet rs) throws SQLException {
        return new Charge(rs.getLong("id"), rs.getString("nom"), rs.getString("type"),
                rs.getBigDecimal("montantPrevu"), rs.getString("periodicite"), rs.getLong("cabinet_id"));
    }

    @Override
    public List<Charge> findAll() {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Charge ORDER BY nom", ChargeRepoImpl::map));
    }

    @Override
    public Charge findById(Long id) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Charge WHERE id = ?",
                ChargeRepoImpl::map, id).orElse(null));
    }

    @Override
    public Charge save(Charge c) {
        return sql(() -> {
            long id = Jdbc.insert(cx(), "INSERT INTO Charge (nom, type, montantPrevu, periodicite, cabinet_id) "
                            + "VALUES (?, ?, ?, ?, ?)",
                    c.getNom(), c.getType(), c.getMontantPrevu(), c.getPeriodicite(), c.getIdCabinet());
            return findById(id);
        });
    }

    @Override
    public boolean update(Charge c) {
        return sql(() -> Jdbc.update(cx(), "UPDATE Charge SET nom = ?, type = ?, montantPrevu = ?, "
                        + "periodicite = ? WHERE id = ?",
                c.getNom(), c.getType(), c.getMontantPrevu(), c.getPeriodicite(), c.getIdCharge()) > 0);
    }

    @Override
    public boolean delete(Charge c) {
        return false; // une charge utilisée par des dépenses ne se supprime pas
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }

    @Override
    public List<Charge> findByCabinet(Long idCabinet) {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Charge WHERE cabinet_id = ? ORDER BY nom",
                ChargeRepoImpl::map, idCabinet));
    }
}
