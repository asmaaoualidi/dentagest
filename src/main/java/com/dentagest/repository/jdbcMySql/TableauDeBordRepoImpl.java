package com.dentagest.repository.jdbcMySql;

import com.dentagest.dto.tableaudebord.LigneCabinetDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.repository.api.TableauDeBordRepo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implémentation JDBC de TableauDeBordRepo : uniquement des requêtes COUNT(*). */
public class TableauDeBordRepoImpl implements TableauDeBordRepo {

    /**
     * Une ligne par cabinet. Chaque colonne est une petite sous-requête COUNT(*) :
     * plus simple à lire qu'une seule grande jointure.
     */
    private static final String PAR_CABINET =
            "SELECT c.nom,"
            + " (SELECT COUNT(*) FROM `user` u WHERE u.cabinet_id = c.id AND u.statut = 'ACTIF') AS comptes,"
            + " (SELECT COUNT(*) FROM `user` u JOIN role r ON r.id = u.role_id"
            + "   WHERE u.cabinet_id = c.id AND u.statut = 'ACTIF' AND r.nom = 'MEDECIN') AS medecins,"
            + " (SELECT COUNT(*) FROM `user` u JOIN role r ON r.id = u.role_id"
            + "   WHERE u.cabinet_id = c.id AND u.statut = 'ACTIF' AND r.nom = 'SECRETAIRE') AS secretaires"
            + " FROM cabinet c ORDER BY c.nom";

    private final Connection connection;

    public TableauDeBordRepoImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int compterComptes(String statut) {
        return compter("SELECT COUNT(*) FROM `user` WHERE statut = ?", statut);
    }

    @Override
    public int compterComptesActifs(String role) {
        return compter("SELECT COUNT(*) FROM `user` u JOIN role r ON r.id = u.role_id"
                + " WHERE u.statut = 'ACTIF' AND r.nom = ?", role);
    }

    @Override
    public int compterCabinets() {
        return compter("SELECT COUNT(*) FROM cabinet", null);
    }

    @Override
    public List<LigneCabinetDto> statistiquesParCabinet() {
        List<LigneCabinetDto> lignes = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(PAR_CABINET);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lignes.add(new LigneCabinetDto(rs.getString("nom"), rs.getInt("comptes"),
                        rs.getInt("medecins"), rs.getInt("secretaires")));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant la lecture des statistiques par cabinet", e);
        }
        return lignes;
    }

    /** Exécute un COUNT(*) avec au plus un paramètre (null = aucun paramètre). */
    private int compter(String sql, String parametre) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (parametre != null) {
                ps.setString(1, parametre);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur pendant le calcul du tableau de bord", e);
        }
    }
}
