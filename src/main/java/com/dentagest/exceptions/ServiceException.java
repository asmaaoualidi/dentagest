package com.dentagest.exceptions;

/** Erreur métier levée par la couche service (règle de gestion non respectée, élément introuvable…). */
public class ServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
