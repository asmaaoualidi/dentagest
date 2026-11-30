package com.dentagest.repository.jdbcMySql;


import com.dentagest.exceptions.FinanceException;
import com.dentagest.util.Tx;
import java.sql.Connection;
import java.sql.SQLException;

abstract class BaseRepo {

    protected Connection cx() {
        return Tx.connexion();
    }

    protected <T> T sql(Tx.Work<T> travail) {
        try {
            return travail.run();
        } catch (SQLException e) {
            throw new FinanceException("Erreur base de données : " + e.getMessage(), e);
        }
    }
}
