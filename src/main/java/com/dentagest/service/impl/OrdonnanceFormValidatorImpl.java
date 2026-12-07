package com.dentagest.service.impl;

import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import com.dentagest.dto.ordonnance.PrescriptionRequest;
import com.dentagest.service.api.OrdonnanceFormValidator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Règles de saisie d'une ordonnance : au moins une prescription (CA-19), quantité > 0 (CA-20). */
public class OrdonnanceFormValidatorImpl implements OrdonnanceFormValidator {

    @Override
    public Map<String, String> valider(OrdonnanceCreateRequest r) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (r == null) {
            erreurs.put("prescriptions", "Formulaire vide.");
            return erreurs;
        }
        if (r.idConsultation() == null) {
            erreurs.put("idConsultation", "La consultation est obligatoire.");
        }
        if (r.prescriptions() == null || r.prescriptions().isEmpty()) {
            erreurs.put("prescriptions", "Ajoutez au moins un médicament à l'ordonnance.");
            return erreurs;
        }
        int numero = 1;
        for (PrescriptionRequest p : r.prescriptions()) {
            if (p == null || p.idMedicament() == null) {
                erreurs.put("medicament" + numero, "Ligne " + numero + " : choisissez un médicament.");
            }
            if (p == null || p.quantite() == null || p.quantite() <= 0) {
                erreurs.put("quantite" + numero, "Ligne " + numero + " : la quantité doit être supérieure à 0.");
            }
            if (p != null && p.posologie() != null && p.posologie().trim().length() > 200) {
                erreurs.put("posologie" + numero, "Ligne " + numero + " : la posologie dépasse 200 caractères.");
            }
            numero++;
        }
        return erreurs;
    }
}
