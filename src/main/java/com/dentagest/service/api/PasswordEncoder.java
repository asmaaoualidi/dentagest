package com.dentagest.service.api;

/** Hachage des mots de passe (BNF-01 : aucun mot de passe en clair dans la base). */
public interface PasswordEncoder {

    /** Retourne le hash à enregistrer en base. */
    String encoder(String motDePasse);

    /** Vrai si le mot de passe saisi correspond au hash enregistré. */
    boolean correspond(String motDePasse, String hashEnregistre);
}
