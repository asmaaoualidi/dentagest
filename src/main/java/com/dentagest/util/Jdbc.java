
package com.dentagest.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Jdbc {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private Jdbc() {
    }

    public static <T> List<T> query(
            Connection c,
            String sql,
            RowMapper<T> mapper,
            Object... params
    ) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                List<T> lignes = new ArrayList<>();

                while (rs.next()) {
                    lignes.add(mapper.map(rs));
                }

                return lignes;
            }
        }
    }

    public static <T> Optional<T> queryOne(
            Connection c,
            String sql,
            RowMapper<T> mapper,
            Object... params
    ) throws SQLException {

        List<T> lignes = query(c, sql, mapper, params);

        if (lignes.isEmpty() || lignes.get(0) == null) {
            return Optional.empty();
        }

        return Optional.of(lignes.get(0));
    }

    public static int update(
            Connection c,
            String sql,
            Object... params
    ) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /**
     * INSERT : retourne l'identifiant généré (AUTO_INCREMENT).
     */
    public static long insert(
            Connection c,
            String sql,
            Object... params
    ) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
        )) {

            bind(ps, params);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }

                throw new SQLException("Aucun identifiant généré.");
            }
        }
    }

    /**
     * SELECT SUM(...) : retourne 0.00 s'il n'y a aucune valeur.
     */
    public static BigDecimal sum(
            Connection c,
            String sql,
            Object... params
    ) throws SQLException {

        return queryOne(
                c,
                sql,
                rs -> rs.getBigDecimal(1),
                params
        )
                .orElse(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private static void bind(
            PreparedStatement ps,
            Object[] params
    ) throws SQLException {

        for (int i = 0; i < params.length; i++) {

            Object v = params[i];
            int idx = i + 1;

            if (v instanceof LocalDate d) {
                ps.setDate(idx, Date.valueOf(d));

            } else if (v instanceof LocalDateTime t) {
                ps.setTimestamp(idx, Timestamp.valueOf(t));

            } else if (v instanceof Enum<?> e) {
                ps.setString(idx, e.name());

            } else {
                ps.setObject(idx, v);
            }
        }
    }
}
