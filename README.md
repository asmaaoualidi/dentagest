# DentaGest

Application de bureau de **gestion de cabinet dentaire** : patients, dossiers médicaux, rendez-vous, consultations,
ordonnances, certificats, factures, paiements et caisse.

Projet du module *Java avancée* — EMSI Rabat, 4IIR, 2026-2027.
Encadrant : **Pr. Omar El Midaoui**. 

| | |
| --- | --- |
| Langage | Java 23 |
| Interface | Swing |
| Accès aux données | JDBC (sans Spring ni ORM, comme l'impose le cahier des charges) |
| Base de données | MySQL 8.0.16 ou plus (contraintes `CHECK`) |
| Build | Maven |
| PDF | iText 7 (`itext7-core` 7.2.5) |
| Tests | JUnit 4 |
| Autres | Lombok, `mysql-connector-j` |

---

## Sommaire

1. [Équipe et répartition](#1-équipe-et-répartition)
2. [Fonctionnalités](#2-fonctionnalités)
3. [Rôles et droits](#3-rôles-et-droits)
4. [Installation](#4-installation)
5. [Lancer l'application](#5-lancer-lapplication)
6. [Comptes de démonstration](#6-comptes-de-démonstration)
7. [Architecture du code](#7-architecture-du-code)
8. [Détail par module](#8-détail-par-module)
9. [Tests](#9-tests)
10. [Plan de sprints](#10-plan-de-sprints)
11. [Organisation du travail](#11-organisation-du-travail)
12. [Reste à faire](#12-reste-à-faire)
13. [Problèmes fréquents](#13-problèmes-fréquents)

---

## 1. Équipe et répartition

Quatre membres. Chacun possède un domaine et le réalise de bout en bout : tables et données de test, accès aux
données, service, écrans Swing, tests.

| Membre | Domaine | Besoins (BF) | Classes et tables | Écrans |
| --- | --- | --- | --- | --- |
| **Sara Moudnib** | Utilisateurs, cabinet et patients | BF-02 à BF-08 | Cabinet, Role, User, Medecin, Patient | Utilisateurs, Cabinet, E-02 Patients |
| **Mohamed Abbad** | Dossier médical, antécédents et rendez-vous | BF-09 à BF-14 | DossierMedical, Antecedent, PatientAntecedent, RDV | E-03 Agenda, Dossier médical |
| **Asmaa Oualidi** | Soins : consultations, ordonnances, certificats | BF-15 à BF-22, BF-23 (ordonnances et certificats) | Consultation, Act, ConsultationActe, Ordonnance, Prescription, Medicament, Certificat | E-05 Consultation, catalogues des actes et des médicaments |
| **Maryam Khalfaoui** | Finances : factures, paiements, caisse | BF-24 à BF-32, BF-23 (factures) | Facture, Paiement, SituationFinanciere, Caisse, Charge, Depense | E-04 Facture et paiement, E-06 Caisse, Charges et dépenses |

Écart avec le chapitre 4 du cahier des charges : la gestion des patients (BF-07, BF-08) passe de Mohamed à Sara.
L'authentification (BF-01) et la maquette E-01 sont **exclues** du plan.

---

## 2. Fonctionnalités

### Utilisateurs, cabinets et patients
- Comptes utilisateurs : login unique, statut actif ou désactivé, un seul rôle par compte (BF-02, BF-03).
- Contrôle des accès selon le rôle (BF-04).
- Gestion des cabinets, ICE unique, en-tête des documents PDF (BF-05, BF-06).
- Patients : création, modification, recherche par CIN, nom ou prénom (BF-07).
- Création automatique du dossier médical avec le patient (BF-08).

### Dossier médical, antécédents, rendez-vous
- Médecin traitant choisi parmi les comptes médecin (BF-09).
- Dossier médical complet : rendez-vous, consultations, ordonnances, certificats (BF-10).
- Antécédents à partir d'une liste de référence (BF-11).
- Rendez-vous : planifier, modifier, annuler (BF-12) ; statuts prévu, confirmé, annulé, terminé (BF-13).
- Agenda d'un jour : heure, patient, motif, statut (BF-14).

### Soins
- Consultation : date, diagnostic, remarque (BF-15).
- Actes réalisés avec dent facultative ; le prix appliqué est conservé même si le catalogue change (BF-16, CA-16).
- Total calculé automatiquement, par exemple 300 + 500 = 800 MAD (BF-17).
- Catalogue des actes, prix de base strictement positif (BF-18).
- Ordonnances et prescriptions : au moins une prescription, quantité strictement positive (BF-19, BF-20).
- Catalogue des médicaments : suppression refusée si le médicament est utilisé (BF-21).
- Certificats médicaux : durée de repos jamais négative (BF-22).
- Export PDF avec l'en-tête du cabinet (BF-23).

### Finances
- Facture : numéro unique du type `FAC-2026-0142`, une seule facture par consultation, montant égal au total des actes (BF-24).
- Paiements totaux ou partiels ; un paiement supérieur au reste à payer est refusé (BF-25).
- Situation financière recalculée après chaque paiement : crédit = total facturé − total payé (BF-26, BF-27).
- Caisse : un paiement augmente le solde, une dépense le diminue, dans une transaction (BF-28, BF-31).
- Charges et dépenses rattachées à une charge (BF-29, BF-30).
- Consultation de la caisse : solde, entrées, sorties, journal (BF-32).
- Export PDF des factures (BF-23).

---

## 3. Rôles et droits

La matrice complète est dans `securite/Droit.java`. Elle a été mise à jour après les remarques du professeur
(06/12/2026) : l'administrateur gère seulement les comptes et les cabinets.

| Domaine | Administrateur | Secrétaire | Médecin |
| --- | --- | --- | --- |
| Comptes, cabinets | Gérer | — | — |
| Patients | — | Gérer | Consulter |
| Antécédents, dossier médical | — | — | Gérer |
| Rendez-vous | — | Gérer | — |
| Agenda | — | Gérer | Consulter |
| Consultations, ordonnances, certificats (et leurs PDF) | — | — | Gérer |
| Catalogues des actes et des médicaments | — | Consulter | Gérer |
| Factures, paiements (et PDF des factures) | — | Gérer | — |
| Situation financière | — | Consulter | — |
| Charges et dépenses | — | Consulter | Gérer |
| Caisse | — | Gérer | Consulter |

Chaque service vérifie le droit en première ligne, même si le menu est masqué :

```java
controleAcces.verifierGestion(Droit.FACTURES);
```

---

## 4. Installation

**Prérequis** : JDK 23, Maven, MySQL 8.0.16 ou plus, IntelliJ IDEA (conseillé).

1. Démarrer MySQL.
2. Créer la base, les tables et les données de test :
   ```bash
   mysql -u root -p < src/main/resources/db/schema.sql
   ```
   > ⚠️ Le script **supprime puis recrée** les tables. À ne pas lancer sur des données à conserver.
3. Régler la connexion dans `src/main/resources/db/application.properties` :
   ```properties
   db.url=jdbc:mysql://localhost:3306/dentagest?useSSL=false&serverTimezone=UTC
   db.user=root
   db.password=VOTRE_MOT_DE_PASSE
   ```
   Pour ne pas envoyer son mot de passe local sur GitHub :
   ```bash
   git update-index --assume-unchanged src/main/resources/db/application.properties
   ```
4. Dans IntelliJ : recharger le projet Maven (ou `mvn clean compile`).

### Ordre des scripts

| Script | Rôle |
| --- | --- |
| `src/main/resources/db/schema.sql` | Tables et données de test de tous les modules |
| `src/main/resources/sql/donnees_test.sql` | Données de test du module Finances (caisse ouverte à 0, consultation fictive) |

La table `dossiermedical` (module 2) doit exister **avant** les tables qui la référencent : `consultation` et
`SituationFinanciere`. Voir [Problèmes fréquents](#13-problèmes-fréquents).

---

## 5. Lancer l'application

| Classe principale | Usage |
| --- | --- |
| `com.dentagest.Module1App` | Fenêtre principale unifiée : choix d'un profil, menu selon le rôle, écrans Utilisateurs, Cabinet, Patients, Antécédents, Actes, Médicaments, Consultations |
| `com.dentagest.DentaGestApp` | Version du module Finances et Agenda (choix Administrateur ou Secrétaire) |
| `com.dentagest.dev.DemoSoins` | Démonstration des services de soins |
| `com.dentagest.dev.DemoFinance` | Démonstration des services financiers |
| `com.dentagest.dev.DemoPdf` | Génère `facture_FAC-2026-0001.pdf` |

Dans IntelliJ : clic droit sur la classe → *Run 'Module1App.main()'*.

L'authentification est hors du plan. Au démarrage, on choisit un compte actif ; `UtilisateurCourant` garde alors son
login, son rôle, son id et son cabinet. Pour tester un module seul, sans écran de choix :

```java
UtilisateurCourant.simuler("n.idrissi", TypeRole.SECRETAIRE);
```

### Scénario de démonstration (finances)

1. Rôle **Secrétaire** : établir la facture de la consultation 1 (800 MAD).
2. Enregistrer un paiement de 400 MAD : le reste passe à 400 MAD.
3. Tenter un paiement de 500 MAD : il est refusé (dépasse le reste).
4. Enregistrer un second paiement de 400 MAD : la facture est payée.
5. Créer la charge *Loyer* (3 500 MAD) et enregistrer la dépense.
6. Ouvrir la **Caisse** : entrées 800 MAD, sorties 3 500 MAD, solde −2 700 MAD.

Exemple du cahier des charges à retrouver aux tests : 800 MAD facturés, 400 MAD payés ; caisse 18 900 − 6 450 = 12 450 MAD.

---

## 6. Comptes de démonstration

| Rôle | Login | Mot de passe | Statut |
| --- | --- | --- | --- |
| Administrateur | `k.alaoui` | `Admin@2026` | Actif |
| Médecin | `dr.tazi` | `Medecin@2026` | Actif |
| Médecin | `dr.benjelloun` | `Medecin@2026` | Actif |
| Secrétaire | `n.idrissi` | `Secretaire@2026` | Actif |
| Secrétaire | `h.mansouri` | `Secretaire@2026` | **Désactivé** (test de CA-02) |
| Secrétaire (cabinet de Salé) | `r.chami` | `Secretaire@2026` | Actif |

Les mots de passe sont stockés hachés (PBKDF2), jamais en clair. Pour créer une consultation, il faut un compte
**médecin** (`dr.tazi` ou `dr.benjelloun`) : la consultation enregistre l'id du médecin connecté.

---

## 7. Architecture du code

Trois couches, comme l'impose le cahier des charges :

```text
Présentation (Swing)  →  Service (règles de gestion + droits)  →  Repository (JDBC)  →  MySQL
```

Règle : **aucune requête SQL en dehors du package `repository`**, aucune dans les fenêtres.

```text
src/main
├── java/com/dentagest
│   ├── Module1App.java, DentaGestApp.java     points d'entrée
│   ├── config/        ApplicationContext (assemblage de tout), DatabaseConnection
│   ├── domain/        entités et énumérations (Patient, Consultation, Facture, TypeRole...)
│   ├── dto/           requêtes et réponses entre couches, par domaine
│   ├── exceptions/    ServiceException, ValidationException, AccesRefuseException,
│   │                  RepositoryException, FinanceException
│   ├── repository/
│   │   ├── api/       contrats (interfaces)
│   │   └── jdbcMySql/ implémentations JDBC
│   ├── securite/      Droit, NiveauAcces, ControleAcces, UtilisateurCourant
│   ├── service/
│   │   ├── api/       contrats des services et des validateurs
│   │   ├── impl/      implémentations
│   │   └── transaction/  JdbcTransactionManager
│   ├── pdf/           DocumentsPdfService, PdfDocumentGenerator (iText)
│   ├── util/          FinanceRules, FacturePdfExporter, outils JDBC
│   ├── ui/            contrôleurs, thème de la charte, écrans et boîtes de dialogue
│   └── dev/           classes de démonstration
└── resources
    ├── db/schema.sql, db/application.properties
    └── sql/donnees_test.sql
```

`ApplicationContext` est un singleton qui crée la connexion, puis les repositories, services et contrôleurs, et
les expose aux écrans.

> **Provisoire** : le lien patient → dossier médical est `dossierLookup = idPatient -> idPatient`
> (`ApplicationContext`). Il sera remplacé par le vrai service du dossier médical (voir
> [Reste à faire](#12-reste-à-faire)).

---

## 8. Détail par module

### Module 1 — Utilisateurs, cabinets, patients, antécédents (Sara Moudnib)

Changements après les remarques du professeur (06/12/2026) :
- **Administrateur** : seulement les utilisateurs et les cabinets.
- **Plusieurs cabinets** : écran *Cabinets* (liste, ajout, modification, ICE unique) ; chaque utilisateur est rattaché à
  un cabinet. L'en-tête des PDF est celui du cabinet de l'utilisateur connecté.
- **Antécédents (BF-11)** : liste de référence (écran *Antécédents* du médecin) et antécédents de chaque patient
  (bouton *Antécédents* de l'écran Patients). Tables `antecedent` et `patient_antecedent`.

Points d'accès pour les autres modules :
- En-tête des PDF (BF-06) : `CabinetService.getEnTeteDocuments()`.
- Médecins pour le médecin traitant (BF-09) : `UserService.listerMedecinsActifs()`.
- Antécédents d'un patient : `AntecedentService.listerDuPatient(idPatient)`.

### Module 2 — Dossier médical et rendez-vous (Mohamed Abbad)

Table `rendez_vous` et `AgendaPanel` / `CalendrierPanel` (écran Agenda). La table `dossiermedical`, le service du
dossier et l'écran du dossier complet restent à publier (voir [Reste à faire](#12-reste-à-faire)).
`ConsultationsView.afficherDossier(idDossier, nomPatient)` permet au dossier médical d'ouvrir directement l'écran des
consultations.

### Module 3 — Soins (Asmaa Oualidi)

- **Catalogue des actes** : `ActService` (prix de base strictement positif ; un acte déjà utilisé ne se supprime pas).
- **Consultations** : `ConsultationService`, liée à un dossier médical et à un médecin.
- **Actes réalisés** : dent facultative (numérotation à deux chiffres, ex. 38) ; prix appliqué conservé (CA-16).
- **Total automatique** (BF-17) : recalculé à chaque ajout ou retrait d'acte, dans la même transaction.
- **Ordonnances, prescriptions, médicaments, certificats** : services, écrans (`OrdonnanceDialog`, `CertificatDialog`,
  `DocumentsDialog`) et export PDF via `DocumentsPdfService` (en-tête du cabinet).
- **Pour le dossier médical complet** : `ConsultationService.listerParDossier(idDossier)`.

```java
ConsultationService consultations = ApplicationContext.getInstance().getConsultationService();
List<ConsultationDto> liste = consultations.listerParDossier(idDossier);
```

Données de test : 6 actes avec prix, 5 médicaments, 3 consultations (dossiers 1 à 3, médecins `dr.tazi` et
`dr.benjelloun`), 2 ordonnances, 1 certificat.

### Module 4 — Finances (Maryam Khalfaoui)

Services de facturation, paiements, situation financière, caisse, charges et dépenses ; écrans dans `ui/view`
(`FacturePaiementPanel`, `SituationFinancierePanel`, `ChargesDepensesPanel`, `CaissePanel`) et contrôleurs dans
`ui/controller`. Export PDF des factures : `util/FacturePdfExporter`.

---

## 9. Tests

```bash
mvn test
```

| Classe | Contenu |
| --- | --- |
| `securite/ControleAccesTest` | Une action hors droits est refusée, même si le menu est masqué |
| `service/ValidateursTest` | Validateurs de formulaires |
| `service/SoinsServicesTest` | Consultations, actes, total, ordonnances, certificats |

Tests prévus au sprint 4 : recherche sur plusieurs centaines de patients (BNF-04), agenda sur un grand jeu de données,
transaction patient + dossier, PDF (bon patient, bon contenu, en-tête du cabinet, aucune facture créée par un export),
exemples chiffrés du cahier des charges.

---

## 10. Plan de sprints

Plan établi le 18/11/2026. Les quatre membres travaillent **en parallèle** du premier au dernier sprint, sur les
données fictives du script SQL commun, puis branchent les vrais modules au sprint 3.

| Sprint | Dates | Objectif | Livrable de fin de sprint |
| --- | --- | --- | --- |
| Sprint 1 | 18/11 → 29/11 | Socle : tables, données de test, DAO | Script SQL commun, DAO testés, accord sur les interfaces des services |
| Sprint 2 | 30/11 → 06/12 | Services métier et premiers écrans | Un écran fonctionnel par membre avec les règles de gestion principales |
| Sprint 3 | 07/12 → 13/12 | Fonctionnalités complètes et branchement entre modules | Tous les BF développés, PDF disponibles, modules branchés |
| Sprint 4 | 14/12 → 20/12 | Intégration, tests, corrections, rapport | Application stable, parcours complet testé, **gel du code le 20/12** |
| Finalisation | 21/12 → 22/12 | Livraison | Application, script SQL, rapport et manuel déposés le 22/12 |

### Tâches par membre et par sprint

**Sara Moudnib**
- **S1** : SQL de Cabinet, Role, User, Medecin, Patient avec données de test ; DAO ; classe « utilisateur courant » simulée et interface de contrôle des droits.
- **S2** : services de comptes (CA-02, CA-03), des droits (CA-04) et du cabinet (CA-05) ; service patient avec recherche (CA-07) ; écrans Utilisateurs et Cabinet.
- **S3** : écran E-02 Patients ; BF-08 (patient et dossier dans une seule transaction, avec Mohamed) ; en-tête des PDF (BF-06, CA-06) ; menu latéral selon le rôle.
- **S4** : tests de sécurité (BNF-01, BNF-02) ; test de recherche sur plusieurs centaines de patients (BNF-04) ; revue du module de Mohamed ; chapitre du rapport.

**Mohamed Abbad**
- **S1** : SQL de DossierMedical, Antecedent, PatientAntecedent, RDV avec données de test ; DAO.
- **S2** : service des rendez-vous (CA-12, CA-13, RG-04) ; écran de planification.
- **S3** : écran E-03 Agenda (BF-14, CA-14) ; médecin traitant (BF-09, CA-09) ; antécédents (BF-11, CA-11) ; écran du dossier médical complet (BF-10, CA-10).
- **S4** : contenu clinique masqué à la secrétaire ; test de l'agenda sur un grand jeu de données ; test de la transaction patient + dossier ; revue du module d'Asmaa ; chapitre du rapport.

**Asmaa Oualidi**
- **S1** : SQL de Consultation, Act, ConsultationActe, Ordonnance, Prescription, Medicament, Certificat avec données de test ; DAO.
- **S2** : service des consultations (BF-15 à BF-17) ; écran E-05 ; catalogue des actes (BF-18, CA-18).
- **S3** : ordonnances et prescriptions (BF-19, BF-20) ; catalogue des médicaments (BF-21, RG-12) ; certificats (BF-22) ; boutons *Établir ordonnance* et *Établir certificat* ; classe commune de PDF iText **livrée à Maryam avant le 11/12** (BF-23, CA-23).
- **S4** : tests de la consultation, du total et des PDF ; revue du module de Maryam ; chapitre du rapport.

**Maryam Khalfaoui**
- **S1** : SQL de Facture, Paiement, SituationFinanciere, Caisse, Charge, Depense avec données de test (dont des consultations fictives) ; DAO.
- **S2** : service de facturation (BF-24, CA-24, RG-06) ; paiements (BF-25, CA-25, RG-07) ; écran E-04.
- **S3** : situation financière (BF-26, BF-27, RG-08) ; caisse avec transaction (BF-28, BF-31, RG-09) ; charges et dépenses (BF-29, BF-30, RG-10) ; écrans Charges et Dépenses.
- **S4** : écran E-06 Caisse (BF-32, CA-32) ; export PDF des factures avec la classe d'Asmaa (BF-23) ; tests des exemples du cahier des charges ; revue du module de Sara ; chapitre du rapport.

### Dépendances entre modules

| Dépendance | Solution |
| --- | --- |
| Tout le monde a besoin des comptes et du rôle | Sara publie l'utilisateur courant simulé et l'interface de contrôle des droits avant le 20/11 |
| Le dossier médical (Mohamed) a besoin des patients et des médecins | Le script SQL commun contient des patients, médecins et dossiers fictifs dès le sprint 1 |
| Les finances (Maryam) ont besoin des consultations (Asmaa) | Consultations fictives du script SQL jusqu'au sprint 3 |
| La vue du dossier complet (Mohamed) regroupe les données d'Asmaa | Asmaa publie ses services de lecture (consultations, ordonnances, certificats par dossier) à la fin du sprint 2 |
| Les PDF des factures (Maryam) ont besoin de la classe iText d'Asmaa | Livraison avant le 11/12 ; facture PDF en sprint 4 |
| La création d'un patient crée son dossier (BF-08) | Une seule transaction, codée à deux : Sara et Mohamed, sprint 3 |

### Dernière ligne droite

| Date | Étape |
| --- | --- |
| Dim 20/12 | Gel du code : seules les corrections de bugs sont acceptées |
| Lun 21/12 | Script SQL et application finalisés, rapport relu, manuel terminé, répétition de la démonstration |
| Mar 22/12 | **Livraison** : application, script SQL, diagramme de classes, diagramme de use case, rapport final |

---

## 11. Organisation du travail

- **Git** : une branche par membre ; fusion dans la branche principale à la fin de chaque sprint, après relecture par un autre membre.
- **Point quotidien** : 10 minutes, trois questions : ce qui est fait, ce qui est prévu, ce qui bloque.
- **Fin de sprint (dimanche)** : démonstration de chaque domaine et mise à jour du plan.
- **Revues croisées au sprint 4** : Sara relit Mohamed, Mohamed relit Asmaa, Asmaa relit Maryam, Maryam relit Sara.
- **Structure du code** : trois couches, aucune requête SQL dans les fenêtres, pas de Spring ni d'ORM.

---

## 12. Reste à faire

État relevé dans le code par rapport au plan (à confirmer par l'équipe) :

| Élément | État | Action |
| --- | --- | --- |
| Menu principal : Dossiers médicaux, Rendez-vous, Agenda, Factures, Paiements, Situation financière, Charges, Dépenses, Caisse | Ces entrées ouvrent encore une *page en construction* dans `ui/layout/FenetrePrincipale` | Brancher les écrans de Mohamed (`AgendaPanel`…) et de Maryam (`ui/view`) dans la fenêtre unique (`creerPage`), pour avoir une seule application (sprint 3) |
| Deux points d'entrée (`Module1App` et `DentaGestApp`) | Les finances et l'agenda ne sont lancés que par `DentaGestApp` | Garder un seul point d'entrée à la livraison |
| Table `dossiermedical` | Absente de `schema.sql` (créée à la main ou par `donnees_test.sql`) ; n'a qu'une colonne `id` dans la base locale | Créer la table dans `schema.sql`, avant `consultation` et `SituationFinanciere` |
| Lien patient → dossier (BF-08) | Provisoire : `dossierLookup = idPatient -> idPatient` ; un patient sans ligne dans `dossiermedical` fait échouer la consultation | Créer le dossier dans la même transaction que le patient ; remplacer le lookup par le vrai service |
| Dossier médical complet (BF-10), médecin traitant (BF-09) | Non trouvés dans le code | Mohamed : écran et service du dossier, regroupant rendez-vous, consultations, ordonnances, certificats |
| Messages d'erreur SQL | Le message affiché ne montre pas la cause SQL (ex. « Erreur pendant l'ajout de la consultation ») | Ajouter `e.getMessage()` aux `RepositoryException` ou l'afficher dans les contrôleurs |
| Tests du sprint 4 | Seulement 3 classes de tests | Ajouter les tests de charge (BNF-04), de transaction et de PDF |
| Livrables | Rapport, manuel, diagrammes de classes et de use case | À rédiger avant le 22/12 |

---

## 13. Problèmes fréquents

**« Erreur pendant l'ajout de la consultation »**
La clé étrangère `consultation.dossier_id → dossiermedical.id` est violée : le patient n'a pas de ligne dans
`dossiermedical` (le dossier prend l'id du patient). Dans MySQL :
```sql
INSERT IGNORE INTO dossiermedical (id) SELECT id FROM patient;
```
Vérifier aussi que le compte choisi est un **médecin** présent dans la table `medecin` (ids 2 et 3).

**« Erreur pendant la lecture des antécédents »**
La table `antecedent` n'existe pas dans la base locale. Relancer `schema.sql` en entier, ou créer seulement
`antecedent` et `patient_antecedent` (voir `schema.sql`, section Module 1).

**`schema.sql` s'arrête sur `dossiermedical`**
Le script référence cette table sans la créer. La créer avant :
```sql
CREATE TABLE dossiermedical (id BIGINT AUTO_INCREMENT PRIMARY KEY);
```
Utiliser `BIGINT` pour que la clé étrangère soit compatible avec `dossier_id`.

**Connexion refusée**
Vérifier que MySQL tourne et que `db.url`, `db.user` et `db.password` de
`src/main/resources/db/application.properties` sont corrects. Ne pas publier son mot de passe sur GitHub.

**Après un changement du schéma**
Comparer `SHOW TABLES;` avec les `CREATE TABLE` de `schema.sql` : une table manquante provoque une erreur de lecture
sur l'écran qui l'utilise.