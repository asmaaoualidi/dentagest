package com.dentagest.exceptions;

/**
 * Action refusée parce que le rôle de l'utilisateur courant n'a pas le droit nécessaire (BF-04, CA-04).
 * Elle est levée par les services, donc même si un menu est masqué,
 * l'action reste bloquée.
 */
public class AccesRefuseException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public AccesRefuseException(String message) {
        super(message);
    }
}
