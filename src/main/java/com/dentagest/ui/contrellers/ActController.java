package com.dentagest.ui.contrellers;

import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.dto.catalogue.ActRequest;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.service.api.ActService;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reçoit les actions de l'écran Actes (catalogue, BF-18) et appelle ActService.
 * Il convertit aussi le prix saisi (texte, virgule ou point) en BigDecimal.
 */
public class ActController {

    private final ActService actService;

    public ActController(ActService actService) {
        this.actService = actService;
    }

    public Resultat<List<ActDto>> lister() {
        try {
            return Resultat.ok(actService.lister(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<ActDto> creer(String nom, String prixTexte) {
        Map<String, String> erreursPrix = new LinkedHashMap<>();
        BigDecimal prix = lirePrix(prixTexte, erreursPrix);
        if (!erreursPrix.isEmpty()) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", erreursPrix);
        }
        try {
            ActDto cree = actService.creer(new ActRequest(null, nom, prix));
            return Resultat.ok(cree, "L'acte « " + cree.nom() + " » a été enregistré.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<ActDto> modifier(Long idAct, String nom, String prixTexte) {
        Map<String, String> erreursPrix = new LinkedHashMap<>();
        BigDecimal prix = lirePrix(prixTexte, erreursPrix);
        if (!erreursPrix.isEmpty()) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", erreursPrix);
        }
        try {
            ActDto modifie = actService.modifier(new ActRequest(idAct, nom, prix));
            return Resultat.ok(modifie, "L'acte « " + modifie.nom() + " » a été modifié.");
        } catch (ValidationException e) {
            return Resultat.echec("Veuillez corriger les champs en rouge.", e.getErreurs());
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    public Resultat<Void> supprimer(Long idAct) {
        try {
            actService.supprimer(idAct);
            return Resultat.ok(null, "L'acte a été supprimé.");
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }

    /** Texte vide → null (le service signalera le champ obligatoire). Texte mal formé → erreur. */
    private BigDecimal lirePrix(String texte, Map<String, String> erreurs) {
        if (texte == null || texte.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(texte.trim().replace(',', '.').replace(" ", ""));
        } catch (NumberFormatException e) {
            erreurs.put("prixBase", "Prix invalide : saisissez un nombre (exemple : 300 ou 300,50).");
            return null;
        }
    }
}