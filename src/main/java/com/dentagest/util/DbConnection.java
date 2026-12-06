package com.dentagest.util;
import com.dentagest.exceptions.FinanceException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.function.Supplier;

public final class DbConnection {

    private static Supplier<Connection> fabrique = DbConnection::depuisProprietes;

    private DbConnection() {
    }

    public static Connection getConnection() {
        return fabrique.get();
    }

    /** Utile pour les tests (base en mémoire). */
    public static void setFabrique(Supplier<Connection> nouvelle) {
        fabrique = nouvelle;
    }

    private static Connection depuisProprietes() {
        var cl = Thread.currentThread().getContextClassLoader();
        try (InputStream in = cl.getResourceAsStream("db/application.properties")) {
            if (in == null) {
                throw new FinanceException("Fichier application.properties introuvable.");
            }
            Properties p = new Properties();
            p.load(in);
            String url = p.getProperty("dataSource.url");
            if (url == null) {
                throw new FinanceException("dataSource.url est introuvable. Clés lues dans le fichier : "
                        + p.stringPropertyNames());
            }
            return DriverManager.getConnection(url, p.getProperty("dataSource.user"),
                    p.getProperty("dataSource.pass"));
        } catch (IOException | SQLException e) {
            throw new FinanceException("Connexion à la base impossible : " + e.getMessage(), e);
        }
    }
}
