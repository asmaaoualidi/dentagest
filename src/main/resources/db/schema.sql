-- =============================================================================
-- DentaGest : script SQL commun (MySQL 8)
-- Crée la base, les tables et les données de test.
--
-- Exécution : mysql -u root -p < src/main/resources/db/schema.sql
-- ATTENTION : le script supprime puis recrée les tables (données de test uniquement).
--
-- Organisation : une section par module. Chaque membre ajoute ses tables dans sa section.
-- Les DROP TABLE sont regroupés au début, dans l'ordre inverse des clés étrangères :
-- une table qui référence user ou patient doit être supprimée AVANT elles.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS dentagest
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE dentagest;

-- -----------------------------------------------------------------------------
-- Suppression des tables (les autres modules ajoutent leurs DROP ICI, au-dessus)
-- -----------------------------------------------------------------------------
-- Module 4 (ordre : une table est supprimée avant celles qu'elle référence).
DROP TABLE IF EXISTS Depense;
DROP TABLE IF EXISTS Paiement;
DROP TABLE IF EXISTS Facture;
DROP TABLE IF EXISTS SituationFinanciere;
DROP TABLE IF EXISTS Charge;
DROP TABLE IF EXISTS Caisse;

DROP TABLE IF EXISTS certificat;
DROP TABLE IF EXISTS prescription;
DROP TABLE IF EXISTS ordonnance;
DROP TABLE IF EXISTS rendez_vous;
DROP TABLE IF EXISTS consultation_acte;
DROP TABLE IF EXISTS consultation;

-- MODULE 2 : suppression des tables
DROP TABLE IF EXISTS patient_antecedent;
DROP TABLE IF EXISTS rendez_vous;
DROP TABLE IF EXISTS antecedent;
DROP TABLE IF EXISTS dossiermedical;

DROP TABLE IF EXISTS medicament;
DROP TABLE IF EXISTS act;
DROP TABLE IF EXISTS patient_antecedent;
DROP TABLE IF EXISTS antecedent;
DROP TABLE IF EXISTS jeton_connexion;
DROP TABLE IF EXISTS medecin;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS role;
DROP TABLE IF EXISTS cabinet;
DROP TABLE IF EXISTS patient;


-- =============================================================================
-- MODULE 1 : Utilisateurs, cabinets, patients et antécédents (Sara Moudnib)
-- Tables du dictionnaire de données : Cabinet, Role, User, Medecin, Patient,
-- Antecedent, PatientAntecedent (antécédents repris après les remarques du professeur)
-- =============================================================================

-- Cabinets (BF-05). Remarque du professeur : plusieurs cabinets possibles. ICE unique.
CREATE TABLE cabinet (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nom         VARCHAR(100) NOT NULL,
    adresse     VARCHAR(150) NOT NULL,
    telephone   VARCHAR(20)  NOT NULL,
    email       VARCHAR(100),
    ice         VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_cabinet PRIMARY KEY (id),
    CONSTRAINT uk_cabinet_ice UNIQUE (ice)
);

-- Les trois rôles (BF-03). « nom » prend une valeur de l'énumération Java TypeRole.
CREATE TABLE role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nom         VARCHAR(30)  NOT NULL,
    description VARCHAR(100),
    CONSTRAINT pk_role PRIMARY KEY (id),
    CONSTRAINT uk_role_nom UNIQUE (nom)
);

-- Comptes (BF-02). « user » est écrit entre `backquotes` car c'est un mot réservé dans MySQL.
-- motDePasse contient un hash PBKDF2, jamais le mot de passe en clair (BNF-01).
-- role_id NOT NULL : chaque compte a exactement un rôle (CA-03, RG-03).
CREATE TABLE `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nom         VARCHAR(50)  NOT NULL,
    prenom      VARCHAR(50)  NOT NULL,
    login       VARCHAR(50)  NOT NULL,
    motDePasse  VARCHAR(255) NOT NULL,
    telephone   VARCHAR(20),
    statut      VARCHAR(20)  NOT NULL DEFAULT 'ACTIF',
    role_id     BIGINT       NOT NULL,
    cabinet_id  BIGINT,
    CONSTRAINT pk_user PRIMARY KEY (id),
    CONSTRAINT uk_user_login UNIQUE (login),
    CONSTRAINT chk_user_statut CHECK (statut IN ('ACTIF', 'DESACTIVE')),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES role (id),
    CONSTRAINT fk_user_cabinet FOREIGN KEY (cabinet_id) REFERENCES cabinet (id)
);

-- Héritage User → Medecin : même clé primaire que user.
CREATE TABLE medecin (
    id          BIGINT      NOT NULL,
    specialite  VARCHAR(50) NOT NULL,
    numeroOrdre VARCHAR(30) NOT NULL,
    CONSTRAINT pk_medecin PRIMARY KEY (id),
    CONSTRAINT uk_medecin_numero_ordre UNIQUE (numeroOrdre),
    CONSTRAINT fk_medecin_user FOREIGN KEY (id) REFERENCES `user` (id) ON DELETE CASCADE
);

-- « Se souvenir de moi » (BF-01) : un jeton par poste où l'utilisateur a coché la case.
-- On n'enregistre que le HASH du jeton (SHA-256) : le jeton lui-même reste dans un fichier du poste.
-- ON DELETE CASCADE : si le compte est supprimé, ses jetons disparaissent aussi.
CREATE TABLE jeton_connexion (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    user_id          BIGINT      NOT NULL,
    jeton_hache      VARCHAR(64) NOT NULL,
    date_expiration  DATETIME    NOT NULL,
    CONSTRAINT pk_jeton_connexion PRIMARY KEY (id),
    CONSTRAINT uk_jeton_connexion_hash UNIQUE (jeton_hache),
    CONSTRAINT fk_jeton_connexion_user FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE
);

-- Patients (BF-07). CIN unique.
CREATE TABLE patient (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    cin           VARCHAR(20)  NOT NULL,
    nom           VARCHAR(50)  NOT NULL,
    prenom        VARCHAR(50)  NOT NULL,
    dateNaissance DATE         NOT NULL,
    sexe          VARCHAR(10)  NOT NULL,
    telephone     VARCHAR(20),
    adresse       VARCHAR(100),
    CONSTRAINT pk_patient PRIMARY KEY (id),
    CONSTRAINT uk_patient_cin UNIQUE (cin),
    CONSTRAINT chk_patient_sexe CHECK (sexe IN ('HOMME', 'FEMME'))
);

-- Index pour une recherche rapide par nom et prénom (CA-07, BNF-04). Le CIN a déjà un index (UNIQUE).
CREATE INDEX idx_patient_nom_prenom ON patient (nom, prenom);

-- Liste de référence des antécédents (BF-11). CA-11 : un antécédent n'y est enregistré qu'une fois.
CREATE TABLE antecedent (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nom       VARCHAR(100) NOT NULL,
    categorie VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_antecedent PRIMARY KEY (id),
    CONSTRAINT uk_antecedent_nom UNIQUE (nom),
    CONSTRAINT chk_antecedent_categorie
        CHECK (categorie IN ('MALADIE', 'ALLERGIE', 'TRAITEMENT', 'CHIRURGIE', 'HABITUDE'))
);

-- Table de jointure PatientAntecedent (relation plusieurs-à-plusieurs).
-- CA-11 : un même antécédent peut être associé à plusieurs patients.
-- UNIQUE (patient_id, antecedent_id) empêche d'associer deux fois le même antécédent au même patient.
-- Table commune au module des antécédents (Sara) et à l'écran du dossier médical (Mohamed) :
-- date_ajout prend la date du jour si elle n'est pas donnée ; details est facultatif.
CREATE TABLE patient_antecedent (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    patient_id    BIGINT NOT NULL,
    antecedent_id BIGINT NOT NULL,
    date_ajout    DATE   NOT NULL DEFAULT (CURRENT_DATE),
    details       TEXT,
    CONSTRAINT pk_patient_antecedent PRIMARY KEY (id),
    CONSTRAINT uq_patient_antecedent UNIQUE (patient_id, antecedent_id),
    CONSTRAINT fk_pa_patient    FOREIGN KEY (patient_id)    REFERENCES patient (id),
    CONSTRAINT fk_pa_antecedent FOREIGN KEY (antecedent_id) REFERENCES antecedent (id)
);

-- -----------------------------------------------------------------------------
-- Données de test du module 1
-- -----------------------------------------------------------------------------

INSERT INTO cabinet (id, nom, adresse, telephone, email, ice) VALUES
    (1, 'Cabinet Dentaire DentaGest', '12 avenue Mohammed V, Rabat', '0537000000',
     'contact@dentagest.ma', '001234567000089'),
    (2, 'Cabinet Dentaire DentaGest Salé', '45 boulevard Hassan II, Salé', '0537800000',
     'sale@dentagest.ma', '001234567000097');

INSERT INTO role (id, nom, description) VALUES
    (1, 'ADMINISTRATEUR', 'Gère les comptes et les cabinets'),
    (2, 'MEDECIN',        'Antécédents, consultations, ordonnances, catalogues, charges et dépenses'),
    (3, 'SECRETAIRE',     'Patients, rendez-vous, factures, paiements et caisse');

-- Comptes de démonstration (mots de passe hachés avec PBKDF2) :
--   k.alaoui       / Admin@2026       (administrateur)
--   dr.tazi        / Medecin@2026     (médecin)
--   dr.benjelloun  / Medecin@2026     (médecin)
--   n.idrissi      / Secretaire@2026  (secrétaire)
--   h.mansouri     / Secretaire@2026  (secrétaire, compte DÉSACTIVÉ pour tester CA-02)
--   r.chami        / Secretaire@2026  (secrétaire du second cabinet, à Salé)
INSERT INTO `user` (id, nom, prenom, login, motDePasse, telephone, statut, role_id, cabinet_id) VALUES
    (1, 'Alaoui', 'Karim', 'k.alaoui',
     'pbkdf2$65536$61RZpbF4f8kNGpE32brdRQ==$PpzA/peHmpkMqql/weo8+0er77gXNAFn6ZYMo+YBCTQ=',
     '0661000001', 'ACTIF', 1, NULL),
    (2, 'Tazi', 'Leila', 'dr.tazi',
     'pbkdf2$65536$nl7zO3WCbE1KU03BChNjjA==$P226CGhYX5OwA3t1VYBFtg6mqc6fDn4gcrzgFR8cbGU=',
     '0661000002', 'ACTIF', 2, 1),
    (3, 'Benjelloun', 'Omar', 'dr.benjelloun',
     'pbkdf2$65536$nl7zO3WCbE1KU03BChNjjA==$P226CGhYX5OwA3t1VYBFtg6mqc6fDn4gcrzgFR8cbGU=',
     '0661000003', 'ACTIF', 2, 1),
    (4, 'Idrissi', 'Nadia', 'n.idrissi',
     'pbkdf2$65536$KQrCKvq7PiXGg+eZ5PetxA==$AXbetE6RopCQ+kWrKjjlIexlNojEIti3mzeq/pQ1kME=',
     '0661000004', 'ACTIF', 3, 1),
    (5, 'Mansouri', 'Hind', 'h.mansouri',
     'pbkdf2$65536$KQrCKvq7PiXGg+eZ5PetxA==$AXbetE6RopCQ+kWrKjjlIexlNojEIti3mzeq/pQ1kME=',
     '0661000005', 'DESACTIVE', 3, 1),
    (6, 'Chami', 'Rania', 'r.chami',
     'pbkdf2$65536$KQrCKvq7PiXGg+eZ5PetxA==$AXbetE6RopCQ+kWrKjjlIexlNojEIti3mzeq/pQ1kME=',
     '0661000006', 'ACTIF', 3, 2);

INSERT INTO medecin (id, specialite, numeroOrdre) VALUES
    (2, 'Orthodontie',      'ODM-RBT-10452'),
    (3, 'Parodontologie',   'ODM-RBT-11873');

-- Une vingtaine de patients fictifs.
INSERT INTO patient (cin, nom, prenom, dateNaissance, sexe, telephone, adresse) VALUES
    ('AB123456', 'El Amrani',  'Youssef', '1985-03-14', 'HOMME', '0612345601', 'Agdal, Rabat'),
    ('BE234567', 'Bennani',    'Salma',   '1992-07-22', 'FEMME', '0612345602', 'Hay Riad, Rabat'),
    ('CD345678', 'Chraibi',    'Mehdi',   '1978-11-05', 'HOMME', '0612345603', 'Maarif, Casablanca'),
    ('DA456789', 'Fassi',      'Imane',   '2001-01-30', 'FEMME', '0612345604', 'Centre-ville, Fès'),
    ('EE567890', 'Lahlou',     'Rachid',  '1969-09-18', 'HOMME', '0612345605', 'Souissi, Rabat'),
    ('FA678901', 'Naciri',     'Aya',     '2005-05-12', 'FEMME', '0612345606', 'Hassan, Rabat'),
    ('G789012',  'Ouazzani',   'Hamza',   '1995-12-02', 'HOMME', '0612345607', 'Tabriquet, Salé'),
    ('HH890123', 'Tazi',       'Nora',    '1988-04-27', 'FEMME', '0612345608', 'Océan, Rabat'),
    ('IA901234', 'Zerouali',   'Samir',   '1975-08-09', 'HOMME', '0612345609', 'Bettana, Salé'),
    ('JB012345', 'Idrissi',    'Meryem',  '1999-02-15', 'FEMME', '0612345610', 'Mabella, Rabat'),
    ('KA112233', 'Berrada',    'Anas',    '1982-06-21', 'HOMME', '0612345611', 'Akkari, Rabat'),
    ('LB223344', 'Alami',      'Hiba',    '1997-10-03', 'FEMME', '0612345612', 'Hay Salam, Salé'),
    ('MC334455', 'Kettani',    'Omar',    '1960-01-19', 'HOMME', '0612345613', 'Mers Sultan, Casablanca'),
    ('ND445566', 'Sebti',      'Lina',    '2010-07-07', 'FEMME', '0612345614', 'Hay Nahda, Rabat'),
    ('OE556677', 'Mernissi',   'Adil',    '1990-03-25', 'HOMME', '0612345615', 'Kénitra centre'),
    ('PF667788', 'Guessous',   'Kawtar',  '1984-12-11', 'FEMME', '0612345616', 'Temara'),
    ('QG778899', 'Benkirane',  'Yassine', '1973-05-30', 'HOMME', '0612345617', 'Les Orangers, Rabat'),
    ('RH889900', 'Skalli',     'Ghita',   '2003-09-14', 'FEMME', '0612345618', 'Hay Karima, Salé'),
    ('SJ990011', 'Bouzidi',    'Karim',   '1966-11-28', 'HOMME', NULL,         'Yacoub El Mansour, Rabat'),
    ('TK101112', 'Hajji',      'Sanae',   '1993-08-16', 'FEMME', '0612345620', NULL);

-- Liste de référence des antécédents (BF-11).
INSERT INTO antecedent (id, nom, categorie) VALUES
    (1,  'Diabète de type 2',                 'MALADIE'),
    (2,  'Hypertension artérielle',           'MALADIE'),
    (3,  'Asthme',                            'MALADIE'),
    (4,  'Cardiopathie',                      'MALADIE'),
    (5,  'Allergie à la pénicilline',         'ALLERGIE'),
    (6,  'Allergie au latex',                 'ALLERGIE'),
    (7,  'Allergie aux anesthésiques locaux', 'ALLERGIE'),
    (8,  'Traitement anticoagulant',          'TRAITEMENT'),
    (9,  'Traitement par bisphosphonates',    'TRAITEMENT'),
    (10, 'Extraction des dents de sagesse',   'CHIRURGIE'),
    (11, 'Chirurgie cardiaque',               'CHIRURGIE'),
    (12, 'Tabagisme',                         'HABITUDE'),
    (13, 'Bruxisme',                          'HABITUDE');

-- Antécédents de quelques patients (CA-11 : l'hypertension concerne deux patients).
INSERT INTO patient_antecedent (patient_id, antecedent_id) VALUES
    (1, 1), (1, 5), (1, 12),
    (2, 3),
    (3, 2), (3, 8),
    (5, 4), (5, 8), (5, 11),
    (13, 1), (13, 2);

-- =============================================================================
-- MODULE 2 : Dossier médical, antécédents et rendez-vous (Mohamed Abbad)
-- =============================================================================

-- =========================================
-- DOSSIER MEDICAL
-- Un dossier médical par patient (même définition que la branche de Mohamed).
-- BF-08 : PatientService crée le dossier avec le patient, dans la même transaction.
-- =========================================

CREATE TABLE dossiermedical (
                                id BIGINT NOT NULL AUTO_INCREMENT,
                                patient_id BIGINT NOT NULL,
                                date_creation DATE NOT NULL,
                                observations TEXT,
                                -- BF-09 : médecin traitant du patient (un seul, facultatif, parmi les comptes médecin).
                                medecin_id BIGINT NULL,
                                -- Cabinet qui gère le dossier (modèle du cahier des charges : Cabinet 1 – * DossierMedical).
                                -- Chaque cabinet ne voit que les patients dont il gère le dossier.
                                cabinet_id BIGINT NOT NULL,

                                CONSTRAINT pk_dossiermedical PRIMARY KEY (id),
                                CONSTRAINT uq_dossier_patient UNIQUE (patient_id),
                                CONSTRAINT fk_dossier_patient
                                    FOREIGN KEY (patient_id) REFERENCES patient(id),
                                CONSTRAINT fk_dossier_medecin
                                    FOREIGN KEY (medecin_id) REFERENCES medecin(id),
                                CONSTRAINT fk_dossier_cabinet
                                    FOREIGN KEY (cabinet_id) REFERENCES cabinet(id)
);

-- Un dossier pour chacun des 20 patients de test, avec le même identifiant que le patient
-- (les consultations de test d'Asmaa utilisent les dossiers 1 à 3).
INSERT INTO dossiermedical (id, patient_id, date_creation, cabinet_id)
SELECT id, id, CURDATE(), 1 FROM patient;

-- Les 3 derniers patients de test sont suivis par le cabinet de Salé (2) : la secrétaire r.chami les voit,
-- les comptes du cabinet de Rabat (1) ne les voient pas.
UPDATE dossiermedical SET cabinet_id = 2 WHERE patient_id IN (18, 19, 20);

-- Médecin traitant de quelques patients de test (BF-09) : Dr Tazi (2) et Dr Benjelloun (3).
UPDATE dossiermedical SET medecin_id = 2 WHERE patient_id IN (1, 2, 3, 4, 5);
UPDATE dossiermedical SET medecin_id = 3 WHERE patient_id IN (6, 7, 8);
UPDATE dossiermedical SET observations = 'Patient anxieux : prévoir des séances courtes.' WHERE patient_id = 1;

-- MODULE 2 : RENDEZ-VOUS

CREATE TABLE IF NOT EXISTS rendez_vous (
                                           id BIGINT NOT NULL AUTO_INCREMENT,
                                           patient_id BIGINT NOT NULL,
                                           medecin_id BIGINT NOT NULL,
                                           date_heure DATETIME NOT NULL,
                                           motif VARCHAR(255),
    statut VARCHAR(20) NOT NULL DEFAULT 'PLANIFIE',

    PRIMARY KEY (id),

    CONSTRAINT fk_rdv_patient
    FOREIGN KEY (patient_id) REFERENCES patient(id),

    CONSTRAINT fk_rdv_medecin
    FOREIGN KEY (medecin_id) REFERENCES medecin(id)
    );

-- =============================================================================
-- MODULE 3 : Soins (Asmaa Oualidi)
-- =============================================================================

-- Catalogue des actes (BF-18) : prix de base strictement positif (CA-18).
CREATE TABLE act (
                     id        BIGINT        NOT NULL AUTO_INCREMENT,
                     nom       VARCHAR(100)  NOT NULL,
                     prixBase  DECIMAL(10,2) NOT NULL,
                     CONSTRAINT pk_act PRIMARY KEY (id),
                     CONSTRAINT uk_act_nom UNIQUE (nom),
                     CONSTRAINT chk_act_prix CHECK (prixBase > 0)
);

-- Catalogue des medicaments (BF-21).
CREATE TABLE medicament (
                            id     BIGINT       NOT NULL AUTO_INCREMENT,
                            nom    VARCHAR(100) NOT NULL,
                            forme  VARCHAR(50),
                            dosage VARCHAR(50),
                            CONSTRAINT pk_medicament PRIMARY KEY (id),
                            CONSTRAINT uk_medicament_nom UNIQUE (nom)
);

-- Consultation (BF-15). total = somme des prix appliques (BF-17).
CREATE TABLE consultation (
                              id               BIGINT        NOT NULL AUTO_INCREMENT,
                              dossier_id       BIGINT        NOT NULL,
                              medecin_id       BIGINT        NOT NULL,
                              dateConsultation DATE          NOT NULL,
                              diagnostic       VARCHAR(500),
                              remarque         VARCHAR(500),
                              total            DECIMAL(10,2) NOT NULL DEFAULT 0,
                              terminee         BOOLEAN       NOT NULL DEFAULT FALSE,
                              CONSTRAINT pk_consultation PRIMARY KEY (id),
                              CONSTRAINT chk_consultation_total CHECK (total >= 0),
                              CONSTRAINT fk_consultation_dossier FOREIGN KEY (dossier_id) REFERENCES dossiermedical (id),
                              CONSTRAINT fk_consultation_medecin FOREIGN KEY (medecin_id) REFERENCES medecin (id)
);
CREATE INDEX idx_consultation_dossier ON consultation (dossier_id, dateConsultation);

-- Actes realises (BF-16). numeroDent facultatif ; prixApplique conserve meme si le catalogue change (CA-16).
CREATE TABLE consultation_acte (
                                   id              BIGINT        NOT NULL AUTO_INCREMENT,
                                   consultation_id BIGINT        NOT NULL,
                                   act_id          BIGINT        NOT NULL,
                                   numeroDent      VARCHAR(5),
                                   prixApplique    DECIMAL(10,2) NOT NULL,
                                   CONSTRAINT pk_consultation_acte PRIMARY KEY (id),
                                   CONSTRAINT chk_consultation_acte_prix CHECK (prixApplique >= 0),
                                   CONSTRAINT fk_ca_consultation FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE,
                                   CONSTRAINT fk_ca_act FOREIGN KEY (act_id) REFERENCES act (id)
);

-- Ordonnance (BF-19).
CREATE TABLE ordonnance (
                            id              BIGINT NOT NULL AUTO_INCREMENT,
                            consultation_id BIGINT NOT NULL,
                            dateOrdonnance  DATE   NOT NULL,
                            CONSTRAINT pk_ordonnance PRIMARY KEY (id),
                            CONSTRAINT fk_ordonnance_consultation FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE
);

-- Prescription (BF-20) : quantite strictement positive (CA-20).
-- Pas de ON DELETE CASCADE vers medicament : un medicament utilise ne se supprime pas (RG-12).
CREATE TABLE prescription (
                              id            BIGINT       NOT NULL AUTO_INCREMENT,
                              ordonnance_id BIGINT       NOT NULL,
                              medicament_id BIGINT       NOT NULL,
                              quantite      INT          NOT NULL,
                              posologie     VARCHAR(200),
                              CONSTRAINT pk_prescription PRIMARY KEY (id),
                              CONSTRAINT chk_prescription_quantite CHECK (quantite > 0),
                              CONSTRAINT fk_prescription_ordonnance FOREIGN KEY (ordonnance_id) REFERENCES ordonnance (id) ON DELETE CASCADE,
                              CONSTRAINT fk_prescription_medicament FOREIGN KEY (medicament_id) REFERENCES medicament (id)
);

-- Certificat (BF-22) : duree de repos jamais negative (CA-22).
CREATE TABLE certificat (
                            id              BIGINT       NOT NULL AUTO_INCREMENT,
                            consultation_id BIGINT       NOT NULL,
                            dateCertificat  DATE         NOT NULL,
                            dureeRepos      INT          NOT NULL DEFAULT 0,
                            contenu         VARCHAR(500),
                            CONSTRAINT pk_certificat PRIMARY KEY (id),
                            CONSTRAINT chk_certificat_repos CHECK (dureeRepos >= 0),
                            CONSTRAINT fk_certificat_consultation FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE
);

-- ---------- Donnees de test du module 3 ----------
INSERT INTO act (id, nom, prixBase) VALUES
                                        (1, 'Détartrage',          300.00),
                                        (2, 'Extraction simple',   500.00),
                                        (3, 'Plombage',            400.00),
                                        (4, 'Dévitalisation',      800.00),
                                        (5, 'Couronne céramique', 2500.00),
                                        (6, 'Blanchiment',        1500.00);

INSERT INTO medicament (id, nom, forme, dosage) VALUES
                                                    (1, 'Amoxicilline',                 'Gélule',   '500 mg'),
                                                    (2, 'Paracétamol',                  'Comprimé', '1 g'),
                                                    (3, 'Ibuprofène',                   'Comprimé', '400 mg'),
                                                    (4, 'Métronidazole',                'Comprimé', '500 mg'),
                                                    (5, 'Bain de bouche chlorhexidine', 'Solution', '0,12 %');

-- Consultations fictives : dossiers 1 a 3 (Mohamed) et medecins 2 et 3 (Sara).
INSERT INTO consultation (id, dossier_id, medecin_id, dateConsultation, diagnostic, remarque, total) VALUES
                                                                                                         (1, 1, 2, '2026-11-10', 'Carie molaire',            'Contrôle dans 6 mois', 800.00),
                                                                                                         (2, 2, 2, '2026-11-12', 'Tartre important',         NULL,                   300.00),
                                                                                                         (3, 3, 3, '2026-11-15', 'Dent de sagesse incluse',  'Repos conseillé',      500.00);

INSERT INTO consultation_acte (consultation_id, act_id, numeroDent, prixApplique) VALUES
                                                                                      (1, 1, NULL, 300.00),
                                                                                      (1, 2, '38', 500.00),   -- 300 + 500 = 800 MAD
                                                                                      (2, 1, NULL, 300.00),
                                                                                      (3, 2, '48', 500.00);

INSERT INTO ordonnance (id, consultation_id, dateOrdonnance) VALUES
                                                                 (1, 1, '2026-11-10'),
                                                                 (2, 3, '2026-11-15');

INSERT INTO prescription (ordonnance_id, medicament_id, quantite, posologie) VALUES
                                                                                 (1, 1, 2, '1 gélule 3 fois par jour pendant 7 jours'),
                                                                                 (1, 2, 1, '1 comprime si douleur'),
                                                                                 (2, 3, 2, '1 comprime matin et soir');

INSERT INTO certificat (consultation_id, dateCertificat, dureeRepos, contenu) VALUES
    (3, '2026-11-15', 2, 'Repos de 2 jours après extraction');
-- =============================================================================
-- =============================================================================
-- MODULE 4 : Finances (Maryam Khalfaoui)
-- Tables : Caisse, SituationFinanciere, Facture, Paiement, Charge, Depense.
-- Clés BIGINT comme les autres modules (un INT ne peut pas référencer un BIGINT).
-- Références vers les autres modules : cabinet, dossiermedical, consultation (en minuscules).
-- Valeurs : Facture NON_PAYEE | PARTIELLEMENT_PAYEE | PAYEE | ANNULEE ;
--           Situation SOLDEE | EN_COURS ; mode de paiement ESPECES | CARTE | CHEQUE | VIREMENT.
-- Solde de la caisse = entrées (paiements) - sorties (dépenses).
-- =============================================================================

CREATE TABLE Caisse (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    solde         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    dateOuverture DATE          NOT NULL,
    statut        VARCHAR(20)   NOT NULL DEFAULT 'OUVERTE',
    cabinet_id    BIGINT        NOT NULL,
    CONSTRAINT pk_caisse PRIMARY KEY (id),
    CONSTRAINT uq_caisse_cabinet UNIQUE (cabinet_id),
    CONSTRAINT fk_caisse_cabinet FOREIGN KEY (cabinet_id) REFERENCES cabinet (id)
);

CREATE TABLE SituationFinanciere (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    montantTotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    montantPaye  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    credit       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    statut       VARCHAR(20)   NOT NULL DEFAULT 'SOLDEE',
    dossier_id   BIGINT        NOT NULL,
    CONSTRAINT pk_situation PRIMARY KEY (id),
    CONSTRAINT uq_situation_dossier UNIQUE (dossier_id),
    CONSTRAINT ck_situation_statut CHECK (statut IN ('SOLDEE', 'EN_COURS')),
    CONSTRAINT fk_situation_dossier FOREIGN KEY (dossier_id) REFERENCES dossiermedical (id)
);

-- Une consultation produit au plus une facture (RG-06 : UNIQUE).
CREATE TABLE Facture (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    numero          VARCHAR(30)   NOT NULL,
    dateFacture     DATE          NOT NULL,
    montant         DECIMAL(10,2) NOT NULL,
    statut          VARCHAR(20)   NOT NULL DEFAULT 'NON_PAYEE',
    situation_id    BIGINT        NOT NULL,
    consultation_id BIGINT        NOT NULL,
    CONSTRAINT pk_facture PRIMARY KEY (id),
    CONSTRAINT uq_facture_numero UNIQUE (numero),
    CONSTRAINT uq_facture_consultation UNIQUE (consultation_id),
    CONSTRAINT ck_facture_montant CHECK (montant > 0),
    CONSTRAINT ck_facture_statut CHECK (statut IN ('NON_PAYEE', 'PARTIELLEMENT_PAYEE', 'PAYEE', 'ANNULEE')),
    CONSTRAINT fk_facture_situation FOREIGN KEY (situation_id) REFERENCES SituationFinanciere (id),
    CONSTRAINT fk_facture_consultation FOREIGN KEY (consultation_id) REFERENCES consultation (id)
);

CREATE TABLE Paiement (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    datePaiement DATETIME      NOT NULL,
    montant      DECIMAL(10,2) NOT NULL,
    modePaiement VARCHAR(30)   NOT NULL,
    facture_id   BIGINT        NOT NULL,
    caisse_id    BIGINT        NOT NULL,
    CONSTRAINT pk_paiement PRIMARY KEY (id),
    CONSTRAINT ck_paiement_montant CHECK (montant > 0),
    CONSTRAINT fk_paiement_facture FOREIGN KEY (facture_id) REFERENCES Facture (id),
    CONSTRAINT fk_paiement_caisse FOREIGN KEY (caisse_id) REFERENCES Caisse (id)
);

CREATE TABLE Charge (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    nom          VARCHAR(100)  NOT NULL,
    type         VARCHAR(50)   NOT NULL,
    montantPrevu DECIMAL(10,2) NOT NULL,
    periodicite  VARCHAR(30)   NOT NULL,
    cabinet_id   BIGINT        NOT NULL,
    CONSTRAINT pk_charge PRIMARY KEY (id),
    CONSTRAINT ck_charge_montant CHECK (montantPrevu > 0),
    CONSTRAINT fk_charge_cabinet FOREIGN KEY (cabinet_id) REFERENCES cabinet (id)
);

-- Une dépense est toujours rattachée à une charge (RG-10).
CREATE TABLE Depense (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    dateDepense  DATE          NOT NULL,
    montant      DECIMAL(10,2) NOT NULL,
    description  VARCHAR(200),
    modePaiement VARCHAR(30)   NOT NULL,
    charge_id    BIGINT        NOT NULL,
    caisse_id    BIGINT        NOT NULL,
    CONSTRAINT pk_depense PRIMARY KEY (id),
    CONSTRAINT ck_depense_montant CHECK (montant > 0),
    CONSTRAINT fk_depense_charge FOREIGN KEY (charge_id) REFERENCES Charge (id),
    CONSTRAINT fk_depense_caisse FOREIGN KEY (caisse_id) REFERENCES Caisse (id)
);

-- ---------- Données de test du module 4 ----------
-- Caisse ouverte : solde = entrées 800 - sorties 400 = 400 MAD (obligatoire avant le premier paiement).
INSERT INTO Caisse (id, solde, dateOuverture, statut, cabinet_id) VALUES
    (1, 400.00, '2026-11-01', 'OUVERTE', 1);

-- Dossiers 1 et 2 (consultations 1 et 2). Dossier 1 : reste 300 ; dossier 2 : soldé.
INSERT INTO SituationFinanciere (id, montantTotal, montantPaye, credit, statut, dossier_id) VALUES
    (1, 800.00, 500.00, 300.00, 'EN_COURS', 1),
    (2, 300.00, 300.00,   0.00, 'SOLDEE',   2);

INSERT INTO Facture (id, numero, dateFacture, montant, statut, situation_id, consultation_id) VALUES
    (1, 'FAC-2026-0001', '2026-11-10', 800.00, 'PARTIELLEMENT_PAYEE', 1, 1),
    (2, 'FAC-2026-0002', '2026-11-12', 300.00, 'PAYEE',               2, 2);

INSERT INTO Paiement (datePaiement, montant, modePaiement, facture_id, caisse_id) VALUES
    ('2026-11-10 10:45:00', 300.00, 'ESPECES', 1, 1),
    ('2026-11-20 15:10:00', 200.00, 'CARTE',   1, 1),
    ('2026-11-12 11:15:00', 300.00, 'ESPECES', 2, 1);

INSERT INTO Charge (id, nom, type, montantPrevu, periodicite, cabinet_id) VALUES
    (1, 'Loyer',       'Local',       3500.00, 'MENSUELLE',  1),
    (2, 'Électricité', 'Énergie',      650.00, 'MENSUELLE',  1),
    (3, 'Matériel',    'Fournitures', 1200.00, 'PONCTUELLE', 1);

INSERT INTO Depense (dateDepense, montant, description, modePaiement, charge_id, caisse_id) VALUES
    ('2026-11-05', 250.00, 'Électricité de novembre',    'VIREMENT', 2, 1),
    ('2026-11-18', 150.00, 'Gants et consommables',      'ESPECES',  3, 1);

-- Vérification attendue : SELECT solde FROM Caisse;  -- 400.00 = 800 (paiements) - 400 (dépenses)
