package com.dentagest.service.transaction;

import com.dentagest.exceptions.ServiceException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Exécute plusieurs opérations JDBC comme une seule : tout réussit (commit) ou rien n'est gardé (rollback).
 * Exemple : créer le compte dans user ET ses informations dans medecin (BNF-05).
 *
 * Tous les repositories doivent utiliser la MÊME connexion que ce gestionnaire.
 */
public class JdbcTransactionManager {

    private final Connection connection;

    public JdbcTransactionManager(Connection connection) {
        this.connection = connection;
    }

    public <T> T executer(TransactionCallback<T> travail) {
        boolean transactionOuverteIci = false;
        try {
            // Si une transaction est déjà en cours (appel imbriqué), on la réutilise.
            if (connection.getAutoCommit()) {
                connection.setAutoCommit(false);
                transactionOuverteIci = true;
            }
            T resultat = travail.executer();
            if (transactionOuverteIci) {
                connection.commit();
            }
            return resultat;
        } catch (Exception erreur) {
            annuler(transactionOuverteIci, erreur);
            if (erreur instanceof RuntimeException) {
                throw (RuntimeException) erreur;
            }
            throw new ServiceException("Échec de la transaction : " + erreur.getMessage(), erreur);
        } finally {
            if (transactionOuverteIci) {
                remettreAutoCommit();
            }
        }
    }

    private void annuler(boolean transactionOuverteIci, Exception erreurOriginale) {
        if (!transactionOuverteIci) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException e) {
            erreurOriginale.addSuppressed(e);
        }
    }

    private void remettreAutoCommit() {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de rétablir l'auto-commit JDBC", e);
        }
    }
}
