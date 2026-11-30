# DentaGest

Application de gestion de cabinet dentaire — projet du module Java avancée (EMSI Rabat, 4IIR, 2026-2027).
Java, Maven, Swing, JDBC, MySQL 8. Architecture en couches : domain, dto, repository, service, contrôleur, vue, configuration.

## Installation

1. Démarrer MySQL.
2. Créer la base et les données de test :
   ```bash
   mysql -u root -p < src/main/resources/db/schema.sql
   ```
   Le script supprime puis recrée les tables : à ne pas lancer sur des données à conserver.
3. Adapter `src/main/resources/application.properties` (`db.url`, `db.user`, `db.password`).
   Pour ne pas envoyer son mot de passe local sur GitHub :
   ```bash
   git update-index --assume-unchanged src/main/resources/application.properties
   ```
4. Dans IntelliJ : recharger le projet Maven, puis lancer la classe principale du module voulu.

## Module 1 — Utilisateurs, cabinet et patients (Sara Moudnib)

Besoins couverts : BF-02 à BF-07 (BF-08 prévu au sprint 3 avec le module 2).

- **Lancement isolé** : `com.dentagest.Module1App`.
- **Session simulée** : l'authentification (BF-01) est hors du plan. Au démarrage, on choisit un compte actif ;
  `UtilisateurCourant` garde son login et son rôle.
- **Contrôle des droits** : `com.dentagest.securite` contient la matrice du cahier des charges (`Droit`)
  et l'interface `ControleAcces`, à utiliser au début de chaque méthode de service :
  ```java
  controleAcces.verifierGestion(Droit.FACTURES);
  ```
- **En-tête des PDF** (BF-06) : `CabinetService.getEnTeteDocuments()`.
- **Médecins pour le médecin traitant** (BF-09) : `UserService.listerMedecinsActifs()`.
- **Tester un module seul** sans écran de choix : `UtilisateurCourant.simuler("login", TypeRole.SECRETAIRE);`

### Comptes de démonstration

| Rôle | Login | Mot de passe | Statut |
| --- | --- | --- | --- |
| Administrateur | k.alaoui | Admin@2026 | Actif |
| Médecin | dr.tazi | Medecin@2026 | Actif |
| Médecin | dr.benjelloun | Medecin@2026 | Actif |
| Secrétaire | n.idrissi | Secretaire@2026 | Actif |
| Secrétaire | h.mansouri | Secretaire@2026 | Désactivé |

Les mots de passe sont stockés hachés (PBKDF2), jamais en clair.

### Organisation du code du module 1

```text
com.dentagest
├── Module1App.java              lancement du module seul
├── config/ApplicationContext    assemblage des repositories, services, contrôleurs
├── domain/                      Cabinet, Role, User, Medecin, Patient + énumérations
├── dto/utilisateur|cabinet|patient   requêtes et réponses entre couches
├── exceptions/                  ServiceException, ValidationException, AccesRefuseException, RepositoryException
├── repository/api|jdbcMySql     contrats et implémentations JDBC
├── securite/                    Droit, NiveauAcces, UtilisateurCourant, ControleAcces
├── service/api|impl|transaction services, validateurs, hachage, transactions
└── ui/                          contrôleurs, thème de la charte, écrans Swing
```
