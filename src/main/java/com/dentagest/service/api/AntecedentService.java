package com.dentagest.service.api;

import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.antecedent.AntecedentRequest;
import java.util.List;

/**
 * Cas d'utilisation « Gérer les antécédents » (BF-11, CA-11).
 * Deux parties :
 * - la liste de référence (diabète, allergie à la pénicilline…) ;
 * - les antécédents d'un patient, choisis dans cette liste.
 * Réservé au médecin (Droit.ANTECEDENTS).
 */
public interface AntecedentService {

    // ---- Liste de référence

    List<AntecedentDto> listerReference();

    /** CA-11 : un antécédent n'est enregistré qu'une seule fois dans la liste. */
    AntecedentDto creer(AntecedentRequest request);

    AntecedentDto modifier(Long idAntecedent, AntecedentRequest request);

    /** Refusé si l'antécédent est encore associé à un patient. */
    void supprimer(Long idAntecedent);

    // ---- Antécédents d'un patient

    List<AntecedentDto> listerDuPatient(Long idPatient);

    /** CA-11 : un même antécédent peut être associé à plusieurs patients, mais une seule fois au même patient. */
    void ajouterAuPatient(Long idPatient, Long idAntecedent);

    void retirerDuPatient(Long idPatient, Long idAntecedent);
}
