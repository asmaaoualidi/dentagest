package com.dentagest.repository.jdbcMySql;

import com.dentagest.domain.Caisse;
import com.dentagest.dto.MouvementCaisseDto;
import com.dentagest.repository.api.CaisseRepo;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CaisseRepoImpl extends BaseRepo implements CaisseRepo {

    private static final String COLS = "id, solde, dateOuverture, statut, cabinet_id";

    private static Caisse map(ResultSet rs) throws SQLException {
        return new Caisse(rs.getLong("id"), rs.getBigDecimal("solde"), rs.getDate("dateOuverture").toLocalDate(),
                rs.getString("statut"), rs.getLong("cabinet_id"));
    }

    @Override
    public List<Caisse> findAll() {
        return sql(() -> Jdbc.query(cx(), "SELECT " + COLS + " FROM Caisse ORDER BY id", CaisseRepoImpl::map));
    }

    @Override
    public Caisse findById(Long id) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Caisse WHERE id = ?",
                CaisseRepoImpl::map, id).orElse(null));
    }

    @Override
    public Caisse save(Caisse c) {
        return sql(() -> {
            long id = Jdbc.insert(cx(), "INSERT INTO Caisse (solde, dateOuverture, statut, cabinet_id) "
                            + "VALUES (?, ?, ?, ?)",
                    c.getSolde(), c.getDateOuverture(), c.getStatut(), c.getIdCabinet());
            return findById(id);
        });
    }

    @Override
    public boolean update(Caisse c) {
        return sql(() -> Jdbc.update(cx(), "UPDATE Caisse SET statut = ? WHERE id = ?",
                c.getStatut(), c.getIdCaisse()) > 0);
    }

    @Override
    public boolean delete(Caisse c) {
        return false;
    }

    @Override
    public boolean deleteById(Long id) {
        return false;
    }

    /** Version 1.0 : un seul cabinet, donc une seule caisse ouverte. */
    @Override
    public Caisse findOuverte() {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Caisse WHERE statut = 'OUVERTE' "
                + "ORDER BY id LIMIT 1", CaisseRepoImpl::map).orElse(null));
    }

    /** Verrouille la caisse pendant la transaction : le solde ne peut pas être faussé. */
    @Override
    public Caisse findOuverteForUpdate() {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT " + COLS + " FROM Caisse WHERE statut = 'OUVERTE' "
                + "ORDER BY id LIMIT 1 FOR UPDATE", CaisseRepoImpl::map).orElse(null));
    }

    /** delta positif pour un paiement (entrée), négatif pour une dépense (sortie). */
    @Override
    public void ajouterAuSolde(Long idCaisse, BigDecimal delta) {
        sql(() -> Jdbc.update(cx(), "UPDATE Caisse SET solde = solde + ? WHERE id = ?", delta, idCaisse));
    }

    /** Journal des mouvements (paiements et dépenses), du plus récent au plus ancien. */
    @Override
    public List<MouvementCaisseDto> journal(Long idCaisse) {
        return sql(() -> Jdbc.query(cx(),
                "SELECT p.datePaiement AS date_mvt, CONCAT('Paiement facture ', f.numero) AS libelle, "
                        + "'ENTREE' AS type_mvt, p.montant AS montant_mvt "
                        + "FROM Paiement p JOIN Facture f ON f.id = p.facture_id WHERE p.caisse_id = ? "
                        + "UNION ALL "
                        + "SELECT CAST(d.dateDepense AS DATETIME), CONCAT(ch.nom, ' - ', COALESCE(d.description, '')), "
                        + "'SORTIE', d.montant "
                        + "FROM Depense d JOIN Charge ch ON ch.id = d.charge_id WHERE d.caisse_id = ? "
                        + "ORDER BY date_mvt DESC",
                rs -> new MouvementCaisseDto(rs.getTimestamp("date_mvt").toLocalDateTime(),
                        rs.getString("libelle"), MouvementCaisseDto.Type.valueOf(rs.getString("type_mvt")),
                        rs.getBigDecimal("montant_mvt")),
                idCaisse, idCaisse));
    }
}
