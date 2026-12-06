package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Facture;
import com.dentagest.domain.StatutFacture;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FactureRepoImpl extends BaseRepo implements FactureRepo {

    private static final String COLS = "id, numero, dateFacture, montant, statut, situation_id, consultation_id";

    private static Facture map(ResultSet rs) throws SQLException {
        return new Facture(rs.getLong("id"), rs.getString("numero"), rs.getDate("dateFacture").toLocalDate(),
                rs.getBigDecimal("montant"), StatutFacture.valueOf(rs.getString("statut")),
                rs.getLong("situation_id"), rs.getLong("consultation_id"));
    }

    @Override
    public List<Facture> findAll() {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Facture ORDER BY dateFacture DESC, id DESC",
                FactureRepoImpl::map));
    }

    @Override
    public Facture findById(Long id) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Facture WHERE id = ?",
                FactureRepoImpl::map, id).orElse(null));
    }

    @Override
    public Facture save(Facture f) {
        return sql(() -> {
            long id = Jdbc.insert(cx(), "INSERT INTO Facture (numero, dateFacture, montant, statut, situation_id, "
                            + "consultation_id) VALUES (?, ?, ?, ?, ?, ?)",
                    f.getNumero(), f.getDateFacture(), f.getMontant(), f.getStatut(), f.getIdSituation(),
                    f.getIdConsultation());
            return findById(id);
        });
    }

    /** Seul le statut d'une facture peut changer. */
    @Override
    public boolean update(Facture f) {
        return sql(() -> Jdbc.update(cx(), "UPDATE Facture SET statut = ? WHERE id = ?",
                f.getStatut(), f.getIdFacture()) > 0);
    }

    @Override
    public boolean delete(Facture f) {
        return false; // pas de suppression physique : on annule la facture
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }

    @Override
    public Facture findByConsultation(Long idConsultation) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Facture WHERE consultation_id = ?",
                FactureRepoImpl::map, idConsultation).orElse(null));
    }

    /** Verrouille la ligne jusqu'à la fin de la transaction (évite deux paiements simultanés). */
    @Override
    public Facture findByIdForUpdate(Long idFacture) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Facture WHERE id = ? FOR UPDATE",
                FactureRepoImpl::map, idFacture).orElse(null));
    }

    @Override
    public List<Facture> findBySituation(Long idSituation) {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Facture WHERE situation_id = ? "
                + "ORDER BY dateFacture DESC, id DESC", FactureRepoImpl::map, idSituation));
    }

    @Override
    public void updateStatut(Long idFacture, StatutFacture statut) {
        sql(() -> Jdbc.update(cx(), "UPDATE Facture SET statut = ? WHERE id = ?", statut, idFacture));
    }

    /** Total facturé d'une situation financière (factures annulées exclues). */
    @Override
    public BigDecimal totalFacture(Long idSituation) {
        return sql(() -> Jdbc.sum(cx(), "SELECT SUM(montant) FROM Facture WHERE situation_id = ? "
                + "AND statut <> 'ANNULEE'", idSituation));
    }

    /** Prochain numéro de séquence de l'année : FAC-2026-0001, FAC-2026-0002... */
    @Override
    public int prochaineSequence(int annee) {
        String prefixe = "FAC-" + annee + "-";
        return sql(() -> Jdbc.queryOne(cx(), "SELECT numero FROM Facture WHERE numero LIKE ? "
                                + "ORDER BY LENGTH(numero) DESC, numero DESC LIMIT 1",
                        rs -> rs.getString(1), prefixe + "%")
                .map(FinanceRules::sequenceDepuis).orElse(0) + 1);
    }
}
