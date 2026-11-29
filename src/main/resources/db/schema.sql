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
DROP TABLE IF EXISTS medecin;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS role;
DROP TABLE IF EXISTS cabinet;
DROP TABLE IF EXISTS patient;

-- =============================================================================
-- MODULE 1 : Utilisateurs, cabinet et patients (Sara Moudnib)
-- Tables du dictionnaire de données : Cabinet, Role, User, Medecin, Patient
-- =============================================================================

-- Un seul cabinet dans la version 1.0 (BF-05, CA-05).
CREATE TABLE cabinet (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nom         VARCHAR(100) NOT NULL,
    adresse     VARCHAR(150) NOT NULL,
    telephone   VARCHAR(20)  NOT NULL,
    email       VARCHAR(100),
    ice         VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_cabinet PRIMARY KEY (id)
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

-- -----------------------------------------------------------------------------
-- Données de test du module 1
-- -----------------------------------------------------------------------------

INSERT INTO cabinet (id, nom, adresse, telephone, email, ice) VALUES
    (1, 'Cabinet Dentaire DentaGest', '12 avenue Mohammed V, Rabat', '0537000000',
     'contact@dentagest.ma', '001234567000089');

INSERT INTO role (id, nom, description) VALUES
    (1, 'ADMINISTRATEUR', 'Gère les comptes, le cabinet, les catalogues et les finances'),
    (2, 'MEDECIN',        'Dossiers médicaux, consultations, ordonnances et certificats'),
    (3, 'SECRETAIRE',     'Patients, rendez-vous, factures et paiements');

-- Comptes de démonstration (mots de passe hachés avec PBKDF2) :
--   k.alaoui       / Admin@2026       (administrateur)
--   dr.tazi        / Medecin@2026     (médecin)
--   dr.benjelloun  / Medecin@2026     (médecin)
--   n.idrissi      / Secretaire@2026  (secrétaire)
--   h.mansouri     / Secretaire@2026  (secrétaire, compte DÉSACTIVÉ pour tester CA-02)
INSERT INTO `user` (id, nom, prenom, login, motDePasse, telephone, statut, role_id, cabinet_id) VALUES
    (1, 'Alaoui', 'Karim', 'k.alaoui',
     'pbkdf2$65536$61RZpbF4f8kNGpE32brdRQ==$PpzA/peHmpkMqql/weo8+0er77gXNAFn6ZYMo+YBCTQ=',
     '0661000001', 'ACTIF', 1, 1),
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
     '0661000005', 'DESACTIVE', 3, 1);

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

-- =============================================================================
-- MODULE 2 : Dossier médical, antécédents et rendez-vous (Mohamed Abbad)
-- =============================================================================

-- =============================================================================
-- MODULE 3 : Soins (Asmaa Oualidi)
-- =============================================================================

-- =============================================================================
-- MODULE 4 : Finances (Maryam Khalfaoui)
-- =============================================================================
