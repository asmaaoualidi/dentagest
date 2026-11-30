package com.dentagest.service.transaction;

/** Bloc de travail à exécuter dans une transaction (écrit sous forme de lambda : () -> { ... }). */
@FunctionalInterface
public interface TransactionCallback<T> {

    T executer() throws Exception;
}
