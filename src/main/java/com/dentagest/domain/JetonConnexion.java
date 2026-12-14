package com.dentagest.domain;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Jeton « Se souvenir de moi » (BF-01) : une ligne de la table jeton_connexion.
 * Il permet de rouvrir la session d'un compte au prochain lancement, sans saisir le mot de passe.
 * Seul le hash du jeton est enregistré en base (même principe que le mot de passe, BNF-01).
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class JetonConnexion {
    private Long idJeton;
    private Long idUser;
    /** Hash SHA-256 du jeton, jamais le jeton lui-même. */
    private String jetonHache;
    /** Après cette date, le jeton n'est plus accepté. */
    private LocalDateTime dateExpiration;
}
