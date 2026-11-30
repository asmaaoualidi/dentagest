-- =====================================================================
-- DentaGest V1.0 - Module 4 : Finances (Maryam Khalfaoui)
-- Script de creation des tables du Module 4.
-- Prerequis : MySQL 8.0.16+ (CHECK). Les tables Cabinet, DossierMedical et
--             Consultation (Modules 1 a 3) doivent exister AVANT ce script.
-- Utilisation : 1) CREATE DATABASE dentagest;  2) USE dentagest;
--               3) tables des Modules 1 a 3  4) ce script  5) donnees_test.sql
-- Valeurs proposees (a valider avec l'encadrant, PV-03) :
--   Facture   : NON_PAYEE | PARTIELLEMENT_PAYEE | PAYEE | ANNULEE
--   Situation : SOLDEE | EN_COURS
--   Mode de paiement : ESPECES | CARTE | CHEQUE | VIREMENT
-- =====================================================================

CREATE TABLE IF NOT EXISTS Caisse (
                                      id            INT AUTO_INCREMENT PRIMARY KEY,
                                      solde         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    dateOuverture DATE          NOT NULL,
    statut        VARCHAR(20)   NOT NULL DEFAULT 'OUVERTE',
    cabinet_id    INT           NOT NULL,
    CONSTRAINT uq_caisse_cabinet UNIQUE (cabinet_id),
    CONSTRAINT fk_caisse_cabinet FOREIGN KEY (cabinet_id) REFERENCES Cabinet(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS SituationFinanciere (
                                                   id           INT AUTO_INCREMENT PRIMARY KEY,
                                                   montantTotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    montantPaye  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    credit       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    statut       VARCHAR(20)   NOT NULL DEFAULT 'SOLDEE',
    dossier_id   INT           NOT NULL,
    CONSTRAINT uq_situation_dossier UNIQUE (dossier_id),
    CONSTRAINT fk_situation_dossier FOREIGN KEY (dossier_id) REFERENCES DossierMedical(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Facture (
                                       id              INT AUTO_INCREMENT PRIMARY KEY,
                                       numero          VARCHAR(30)   NOT NULL,
    dateFacture     DATE          NOT NULL,
    montant         DECIMAL(10,2) NOT NULL,
    statut          VARCHAR(20)   NOT NULL DEFAULT 'NON_PAYEE',
    situation_id    INT           NOT NULL,
    consultation_id INT           NOT NULL,
    CONSTRAINT uq_facture_numero       UNIQUE (numero),
    CONSTRAINT uq_facture_consultation UNIQUE (consultation_id),   -- RG-06 : une facture max
    CONSTRAINT ck_facture_montant      CHECK (montant > 0),
    CONSTRAINT fk_facture_situation    FOREIGN KEY (situation_id)    REFERENCES SituationFinanciere(id),
    CONSTRAINT fk_facture_consultation FOREIGN KEY (consultation_id) REFERENCES Consultation(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Paiement (
                                        id           INT AUTO_INCREMENT PRIMARY KEY,
                                        datePaiement DATETIME      NOT NULL,
                                        montant      DECIMAL(10,2) NOT NULL,
    modePaiement VARCHAR(30)   NOT NULL,
    facture_id   INT           NOT NULL,
    caisse_id    INT           NOT NULL,
    CONSTRAINT ck_paiement_montant CHECK (montant > 0),
    CONSTRAINT fk_paiement_facture FOREIGN KEY (facture_id) REFERENCES Facture(id),
    CONSTRAINT fk_paiement_caisse  FOREIGN KEY (caisse_id)  REFERENCES Caisse(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Charge (
                                      id           INT AUTO_INCREMENT PRIMARY KEY,
                                      nom          VARCHAR(100)  NOT NULL,
    type         VARCHAR(50)   NOT NULL,
    montantPrevu DECIMAL(10,2) NOT NULL,
    periodicite  VARCHAR(30)   NOT NULL,
    cabinet_id   INT           NOT NULL,
    CONSTRAINT ck_charge_montant CHECK (montantPrevu > 0),
    CONSTRAINT fk_charge_cabinet FOREIGN KEY (cabinet_id) REFERENCES Cabinet(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Depense (
                                       id           INT AUTO_INCREMENT PRIMARY KEY,
                                       dateDepense  DATE          NOT NULL,
                                       montant      DECIMAL(10,2) NOT NULL,
    description  VARCHAR(200),
    modePaiement VARCHAR(30)   NOT NULL,
    charge_id    INT           NOT NULL,                           -- RG-10 : toujours une charge
    caisse_id    INT           NOT NULL,
    CONSTRAINT ck_depense_montant CHECK (montant > 0),
    CONSTRAINT fk_depense_charge  FOREIGN KEY (charge_id) REFERENCES Charge(id),
    CONSTRAINT fk_depense_caisse  FOREIGN KEY (caisse_id) REFERENCES Caisse(id)
    ) ENGINE=InnoDB;