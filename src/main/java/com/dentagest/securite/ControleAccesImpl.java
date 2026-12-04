package com.dentagest.securite;

import com.dentagest.domain.TypeRole;
import com.dentagest.exceptions.AccesRefuseException;

/** Contrôle des droits à partir de la matrice (Droit) et du rôle de l'utilisateur courant. */
public class ControleAccesImpl implements ControleAcces {

    @Override
    public boolean peutGerer(Droit droit) {
        return niveauCourant(droit) == NiveauAcces.GERER;
    }

    @Override
    public boolean peutConsulter(Droit droit) {
        NiveauAcces niveau = niveauCourant(droit);
        return niveau == NiveauAcces.GERER || niveau == NiveauAcces.CONSULTER;
    }

    @Override
    public void verifierGestion(Droit droit) {
        verifierSession();
        if (!peutGerer(droit)) {
            throw new AccesRefuseException(messageRefus(droit, "modifier"));
        }
    }

    @Override
    public void verifierConsultation(Droit droit) {
        verifierSession();
        if (!peutConsulter(droit)) {
            throw new AccesRefuseException(messageRefus(droit, "consulter"));
        }
    }

    private NiveauAcces niveauCourant(Droit droit) {
        if (droit == null || !UtilisateurCourant.estConnecte()) {
            return NiveauAcces.AUCUN;
        }
        return droit.niveauPour(UtilisateurCourant.getRole());
    }

    private void verifierSession() {
        if (!UtilisateurCourant.estConnecte()) {
            throw new AccesRefuseException("Aucune session ouverte : action refusée.");
        }
    }

    private String messageRefus(Droit droit, String verbe) {
        TypeRole role = UtilisateurCourant.getRole();
        return "Accès refusé : le rôle « " + role.getLibelle() + " » ne peut pas "
                + verbe + " « " + droit.getModule() + " » (" + droit.getAction() + ").";
    }
}
