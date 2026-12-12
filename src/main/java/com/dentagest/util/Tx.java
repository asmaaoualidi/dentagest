package com.dentagest.util;

import com.dentagest.config.DatabaseConnection;
import com.dentagest.exceptions.FinanceException;
import java.sql.Connection;
import java.sql.SQLException;

public final class Tx {

    private static final ThreadLocal<Connection> COURANTE = new ThreadLocal<>();

    @FunctionalInterface
    public interface Work<T> {
        T run() throws SQLException;
    }

    private Tx() {
    }

    /** Connexion de la transaction en cours (utilisée par les repositories). */
    public static Connection connexion() {
        Connection c = COURANTE.get();
        if (c == null) {
            throw new FinanceException("Aucune transaction active : appelle le repository depuis un service.");
        }
        return c;
    }

    /** Tout est validé (commit) ou tout est annulé (rollback). */
    public static <T> T execute(Work<T> work) {
        if (COURANTE.get() != null) { // déjà dans une transaction : on la réutilise
            try {
                return work.run();
            } catch (SQLException e) {
                throw new FinanceException("Erreur base de données : " + e.getMessage(), e);
            }
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            boolean ancien = c.getAutoCommit();
            c.setAutoCommit(false);
            COURANTE.set(c);
            try {
                T resultat = work.run();
                c.commit();
                return resultat;
            } catch (SQLException e) {
                annuler(c);
                throw new FinanceException("Erreur base de données : " + e.getMessage(), e);
            } catch (RuntimeException e) {
                annuler(c);
                throw e;
            } finally {
                COURANTE.remove();
                c.setAutoCommit(ancien);
            }
        } catch (SQLException e) {
            throw new FinanceException("Erreur base de données : " + e.getMessage(), e);
        }
    }

    private static void annuler(Connection c) {
        try {
            c.rollback();
        } catch (SQLException ignored) {
            // on laisse remonter l'erreur d'origine
        }
    }
}
