# dentagest
# DentaGest - Gestion d'un cabinet dentaire

Projet du module Java avancée (EMSI Rabat), encadré par Pr. Omar El Midaoui.
Application de bureau Java (Swing, JDBC, MySQL). Données fictives uniquement.

## Prérequis

- JDK [version]
- Maven [version]
- MySQL 8.0 ou supérieur [version utilisée]

## Installation

1. Créer la base dans MySQL Workbench :
   CREATE DATABASE dentagest CHARACTER SET utf8mb4;
2. Exécuter dans l'ordre les scripts de src/main/resources/sql :
   schema.sql, puis donnees_test.sql
3. Copier src/main/resources/application.properties.example vers
   src/main/resources/application.properties, puis y mettre votre mot de passe MySQL.
   Ce fichier n'est jamais envoyé sur GitHub.
4. Lancer la classe com.dentagest.DentaGestApp.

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