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

## Module 1 — Utilisateurs, cabinets, patients et antécédents (Sara Moudnib)

Besoins couverts : BF-02 à BF-07 et BF-11 (antécédents). BF-08 (dossier créé avec le patient) est prévu en fin de projet,
avec le dossier médical.

Changements après les remarques du professeur (06/12/2026) :
- **Administrateur** : seulement les utilisateurs et les cabinets. Les catalogues et les charges passent au médecin,
  la caisse à la secrétaire (voir `securite/Droit.java`).
- **Plusieurs cabinets** : écran « Cabinets » (liste, ajout, modification, ICE unique) ; chaque utilisateur est
  rattaché à un cabinet. L'en-tête des PDF est celui du cabinet de l'utilisateur connecté.
- **Antécédents (BF-11)** : liste de référence (écran « Antécédents » du médecin) et antécédents de chaque patient
  (bouton « Antécédents » de l'écran Patients). Tables `antecedent` et `patient_antecedent`.

- **Lancement isolé** : `com.dentagest.Module1App`.
- **Session simulée** : l'authentification (BF-01) est hors du plan. Au démarrage, on choisit un compte actif ;
  `UtilisateurCourant` garde son login, son rôle et son cabinet.
- **Contrôle des droits** : `com.dentagest.securite` contient la matrice des droits (`Droit`)
  et l'interface `ControleAcces`, à utiliser au début de chaque méthode de service :
  ```java
  controleAcces.verifierGestion(Droit.FACTURES);
  ```
- **En-tête des PDF** (BF-06) : `CabinetService.getEnTeteDocuments()` (cabinet de l'utilisateur connecté).
- **Médecins pour le médecin traitant** (BF-09) : `UserService.listerMedecinsActifs()`.
- **Antécédents d'un patient** (pour le dossier médical) : `AntecedentService.listerDuPatient(idPatient)`.
- **Tester un module seul** sans écran de choix : `UtilisateurCourant.simuler("login", TypeRole.SECRETAIRE);`

### Comptes de démonstration

| Rôle | Login | Mot de passe | Statut |
| --- | --- | --- | --- |
| Administrateur | k.alaoui | Admin@2026 | Actif |
| Médecin | dr.tazi | Medecin@2026 | Actif |
| Médecin | dr.benjelloun | Medecin@2026 | Actif |
| Secrétaire | n.idrissi | Secretaire@2026 | Actif |
| Secrétaire | h.mansouri | Secretaire@2026 | Désactivé |
| Secrétaire (cabinet de Salé) | r.chami | Secretaire@2026 | Actif |

Les mots de passe sont stockés hachés (PBKDF2), jamais en clair.

### Organisation du code du module 1

```text
com.dentagest
├── Module1App.java              lancement du module seul
├── config/ApplicationContext    assemblage des repositories, services, contrôleurs
├── domain/                      Cabinet, Role, User, Medecin, Patient, Antecedent + énumérations
├── dto/utilisateur|cabinet|patient|antecedent   requêtes et réponses entre couches
├── exceptions/                  ServiceException, ValidationException, AccesRefuseException, RepositoryException
├── repository/api|jdbcMySql     contrats et implémentations JDBC
├── securite/                    Droit, NiveauAcces, UtilisateurCourant, ControleAcces
├── service/api|impl|transaction services, validateurs, hachage, transactions
└── ui/                          contrôleurs, thème de la charte, écrans Swing
```
## Module 3 — Soins : consultations, ordonnances, certificats (Asmaa Oualidi)

Besoins couverts : BF-15 à BF-18 (consultations, actes, total, catalogue des actes). Prévus aux sprints suivants : BF-19 à BF-22 (ordonnances, prescriptions, catalogue des médicaments, certificats) et BF-23 (PDF des ordonnances et certificats).

- **Catalogue des actes** : `ActService` (l'administrateur gère, le médecin consulte). Le prix de base est strictement positif (CA-18). Un acte déjà utilisé dans une consultation ne peut pas être supprimé.
- **Consultations** : `ConsultationService` (le médecin gère). Chaque consultation est liée à un dossier médical et à un médecin.
- **Actes réalisés** : un acte s'ajoute avec une dent facultative (numérotation à deux chiffres, par exemple 38). Le prix appliqué est conservé : si le prix du catalogue change plus tard, les anciennes consultations gardent leur prix (CA-16).
- **Total automatique** (BF-17) : le total est recalculé à chaque ajout ou retrait d'acte, dans la même transaction. Exemple des données de test : 300 + 500 = 800 MAD.
- **Pour le dossier médical complet** (BF-10) : `ConsultationService.listerParDossier(idDossier)`. Les ordonnances et les certificats par dossier seront publiés avec le sprint 3.

Exemple d'utilisation depuis un autre module :

    ConsultationService consultations = ApplicationContext.getInstance().getConsultationService();
    List<ConsultationDto> liste = consultations.listerParDossier(idDossier);

### Données de test du module 3

6 actes avec prix, 5 médicaments, 3 consultations (dossiers 1 à 3, médecins `dr.tazi` et `dr.benjelloun`), 2 ordonnances et 1 certificat. Ces données demandent que les tables `medecin` (module 1) et `dossiermedical` (module 2) soient créées avant celles du module 3 dans `schema.sql`.

### Organisation du code du module 3

```
com.dentagest
├── domain/        Act, Consultation, ConsultationActe, Medicament, Ordonnance, Prescription, Certificat
├── dto/catalogue|consultation   requêtes et réponses (ActRequest, ConsultationDto, ActeRealiseRequest...)
├── repository/api|jdbcMySql     ActRepo, ConsultationRepo, MedicamentRepo, OrdonnanceRepo, CertificatRepo
└── service/api|impl             ActService, ConsultationService et leurs validateurs
```

## Scénario de démonstration (Module 4 : Finances)

1. Choisir le rôle Secrétaire : établir la facture de la consultation 1 (800 MAD).
2. Enregistrer un paiement de 400 MAD : le reste passe à 400 MAD.
3. Tenter un paiement de 500 MAD : il est refusé (dépasse le reste).
4. Enregistrer un second paiement de 400 MAD : la facture est payée.
5. Choisir le rôle Administrateur : créer la charge Loyer (3 500 MAD) et enregistrer la dépense.
6. Ouvrir la Caisse : entrées 800 MAD, sorties 3 500 MAD, solde -2 700 MAD.

## Structure du code

com.dentagest.ui (écrans Swing et contrôleurs), service (règles de gestion et droits),
repository (DAO JDBC), domain, dto, config, util, exceptions.
Aucune requête SQL en dehors du package repository.