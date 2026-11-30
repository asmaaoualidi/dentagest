package com.dentagest.securite;

/**
 * Interface de contrôle des droits (BF-04), publiée à toute l'équipe.
 *
 * Les écrans l'utilisent pour masquer un menu ou un bouton (peutGerer / peutConsulter).
 * Les services l'utilisent pour bloquer réellement l'action (verifierGestion / verifierConsultation).
 * C'est ce second contrôle qui répond au critère CA-04 :
 * « une action hors droits est refusée, même si le menu est masqué ».
 */
public interface ControleAcces {

    /** Vrai si le rôle courant a le niveau G (Gérer) sur ce droit. */
    boolean peutGerer(Droit droit);

    /** Vrai si le rôle courant a le niveau C (Consulter) ou G (Gérer) sur ce droit. */
    boolean peutConsulter(Droit droit);

    /** Lève AccesRefuseException si le rôle courant n'a pas le niveau G. */
    void verifierGestion(Droit droit);

    /** Lève AccesRefuseException si le rôle courant n'a ni le niveau C ni le niveau G. */
    void verifierConsultation(Droit droit);
}
