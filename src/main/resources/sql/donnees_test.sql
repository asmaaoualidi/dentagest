-- Donnees fictives pour tester le Module 4 SANS les autres modules.
-- A n'executer que si les tables Cabinet, DossierMedical, Consultation n'existent pas encore.
CREATE TABLE IF NOT EXISTS Cabinet (id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(100));
CREATE TABLE IF NOT EXISTS DossierMedical (id INT AUTO_INCREMENT PRIMARY KEY, cabinet_id INT);
CREATE TABLE IF NOT EXISTS Consultation (id INT AUTO_INCREMENT PRIMARY KEY, dossier_id INT NOT NULL);
CREATE TABLE IF NOT EXISTS ConsultationActe (
                                                id INT AUTO_INCREMENT PRIMARY KEY,
                                                consultation_id INT NOT NULL,
                                                prixApplique DECIMAL(10,2) NOT NULL);

INSERT INTO Cabinet (nom) VALUES ('Cabinet DentaGest');
INSERT INTO DossierMedical (cabinet_id) VALUES (1);
INSERT INTO Consultation (dossier_id) VALUES (1);
INSERT INTO ConsultationActe (consultation_id, prixApplique) VALUES (1, 300.00), (1, 500.00);

-- Caisse ouverte a zero (obligatoire avant le premier paiement)
INSERT INTO Caisse (solde, dateOuverture, statut, cabinet_id) VALUES (0.00, CURRENT_DATE, 'OUVERTE', 1);