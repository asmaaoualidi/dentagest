package com.dentagest.securite;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;

/**
 * Fichier du poste qui garde le jeton « Se souvenir de moi » entre deux lancements.
 *
 * Emplacement par défaut : le dossier personnel de l'utilisateur du système (propriété Java « user.home »),
 * ce qui fonctionne sur tous les systèmes d'exploitation :
 *   Windows : C:\Users\Sara\.dentagest\jeton.txt
 *   macOS   : /Users/sara/.dentagest/jeton.txt
 *   Linux   : /home/sara/.dentagest/jeton.txt
 * Paths.get(...) choisit lui-même le bon séparateur (\ ou /).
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
            reserverAuProprietaire();
        } catch (IOException e) {
            // Sans fichier, l'option ne marche pas, mais la connexion reste valable.
            System.err.println("Jeton « Se souvenir de moi » non enregistré : " + e.getMessage());
        }
    }

    /**
     * Sur macOS et Linux (systèmes « POSIX »), seul le propriétaire peut lire le fichier (droits rw-------).
     * Sous Windows, le dossier personnel est déjà réservé à son utilisateur : rien à faire.
     */
    private void reserverAuProprietaire() {
        if (!FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            return;
        }
        try {
            Files.setPosixFilePermissions(fichier, PosixFilePermissions.fromString("rw-------"));
        } catch (IOException | UnsupportedOperationException e) {
            System.err.println("Droits du jeton local non modifiés : " + e.getMessage());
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
