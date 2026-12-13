package com.dentagest.securite;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Fichier du poste qui garde le jeton « Se souvenir de moi » entre deux lancements.
 *
 * Emplacement par défaut : dossier personnel de l'utilisateur Windows,
 * par exemple C:\Users\Sara\.dentagest\jeton.txt
 *
 * Le fichier contient le jeton en clair : c'est la « clé » du poste.
 * La base, elle, ne contient que son hash (voir AuthServiceImpl).
 */
public class FichierJetonLocal {

    private final Path fichier;

    /** Fichier par défaut, dans le dossier personnel. */
    public FichierJetonLocal() {
        this(Paths.get(System.getProperty("user.home"), ".dentagest", "jeton.txt"));
    }

    /** Autre emplacement : utilisé par le programme de démonstration pour ne pas toucher au vrai fichier. */
    public FichierJetonLocal(Path fichier) {
        this.fichier = fichier;
    }

    /** Lit le jeton enregistré, ou null s'il n'y en a pas. */
    public String lire() {
        if (!Files.exists(fichier)) {
            return null;
        }
        try {
            String jeton = Files.readString(fichier, StandardCharsets.UTF_8).trim();
            return jeton.isEmpty() ? null : jeton;
        } catch (IOException e) {
            return null; // fichier illisible : on redemandera simplement le mot de passe
        }
    }

    public void ecrire(String jeton) {
        try {
            Files.createDirectories(fichier.getParent());
            Files.writeString(fichier, jeton, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Sans fichier, l'option ne marche pas, mais la connexion reste valable.
            System.err.println("Jeton « Se souvenir de moi » non enregistré : " + e.getMessage());
        }
    }

    public void supprimer() {
        try {
            Files.deleteIfExists(fichier);
        } catch (IOException e) {
            System.err.println("Suppression du jeton local impossible : " + e.getMessage());
        }
    }
}
