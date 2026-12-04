package com.dentagest.repository.jdbcMySql;



import com.dentagest.domain.ModePaiement;
import com.dentagest.domain.Paiement;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PaiementRepoImpl extends BaseRepo implements PaiementRepo {

    private static final String COLS = "id, datePaiement, montant, modePaiement, facture_id, caisse_id";

    private static Paiement map(ResultSet rs) throws SQLException {
        return new Paiement(rs.getLong("id"), rs.getTimestamp("datePaiement").toLocalDateTime(),
                rs.getBigDecimal("montant"), ModePaiement.valueOf(rs.getString("modePaiement")),
                rs.getLong("facture_id"), rs.getLong("caisse_id"));
    }

    @Override
    public List<Paiement> findAll() {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Paiement ORDER BY datePaiement DESC, id DESC",
                PaiementRepoImpl::map));
    }

    @Override
    public Paiement findById(Long id) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Paiement WHERE id = ?",
                PaiementRepoImpl::map, id).orElse(null));
    }

    @Override
    public Paiement save(Paiement p) {
        return sql(() -> {
            long id = Jdbc.insert(cx(), "INSERT INTO Paiement (datePaiement, montant, modePaiement, facture_id, "
                            + "caisse_id) VALUES (?, ?, ?, ?, ?)",
                    p.getDatePaiement(), p.getMontant(), p.getModePaiement(), p.getIdFacture(), p.getIdCaisse());
            return findById(id);
        });
    }

    @Override
    public boolean update(Paiement p) {
        return false; // un paiement enregistré ne se modifie pas
    }

    @Override
    public boolean delete(Paiement p) {
        return false; // pas de suppression physique
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }

    @Override
    public List<Paiement> findByFacture(Long idFacture) {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Paiement WHERE facture_id = ? "
                + "ORDER BY datePaiement, id", PaiementRepoImpl::map, idFacture));
    }

    @Override
    public List<Paiement> findBySituation(Long idSituation) {
        return sql(() -> Jdbc.query(cx(), "SELECT p.id, p.datePaiement, p.montant, p.modePaiement, p.facture_id, "
                        + "p.caisse_id FROM Paiement p JOIN Facture f ON f.id = p.facture_id "
                        + "WHERE f.situation_id = ? ORDER BY p.datePaiement DESC, p.id DESC",
                PaiementRepoImpl::map, idSituation));
    }

    @Override
    public BigDecimal totalPayeFacture(Long idFacture) {
        return sql(() -> Jdbc.sum(cx(), "SELECT SUM(montant) FROM Paiement WHERE facture_id = ?", idFacture));
    }

    @Override
    public BigDecimal totalPayeSituation(Long idSituation) {
        return sql(() -> Jdbc.sum(cx(), "SELECT SUM(p.montant) FROM Paiement p JOIN Facture f "
                + "ON f.id = p.facture_id WHERE f.situation_id = ? AND f.statut <> 'ANNULEE'", idSituation));
    }

    /** Entrées de la caisse = somme des paiements. */
    @Override
    public BigDecimal totalEntrees(Long idCaisse) {
        return sql(() -> Jdbc.sum(cx(), "SELECT SUM(montant) FROM Paiement WHERE caisse_id = ?", idCaisse));
    }
}
