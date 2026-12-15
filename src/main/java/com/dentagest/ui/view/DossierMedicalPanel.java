
package com.dentagest.ui.view;

import com.dentagest.config.ApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class DossierMedicalPanel extends JPanel {

    private final Connection connection;

    private final JComboBox<PatientItem> comboPatients =
            new JComboBox<>();

    private final JComboBox<AntecedentItem> comboAntecedents =
            new JComboBox<>();

    private final JTextArea txtObservations =
            new JTextArea(5, 35);

    private final JTextArea txtDetails =
            new JTextArea(3, 35);

    private final DefaultTableModel modele =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Antécédent",
                            "Catégorie", "Date d'ajout", "Détails"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tableau = new JTable(modele);

    public DossierMedicalPanel() {
        this.connection =
                ApplicationContext.getInstance().getConnection();

        construireInterface();
        chargerPatients();
        chargerAntecedents();
    }

    private void construireInterface() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titre = new JLabel("Gestion des dossiers médicaux");
        titre.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(titre, BorderLayout.NORTH);

        JPanel selection = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selection.add(new JLabel("Sélectionner un patient :"));
        selection.add(comboPatients);

        haut.add(selection, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);

        JPanel centre = new JPanel();
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));

        JPanel dossier = new JPanel(new BorderLayout(5, 5));
        dossier.setBorder(
                BorderFactory.createTitledBorder("Dossier médical")
        );

        dossier.add(new JLabel("Observations médicales :"),
                BorderLayout.NORTH);

        txtObservations.setLineWrap(true);
        txtObservations.setWrapStyleWord(true);

        dossier.add(new JScrollPane(txtObservations),
                BorderLayout.CENTER);

        JButton btnEnregistrer = new JButton("Enregistrer le dossier");
        btnEnregistrer.addActionListener(e -> enregistrerDossier());

        dossier.add(btnEnregistrer, BorderLayout.SOUTH);

        JPanel antecedents = new JPanel(new BorderLayout(5, 5));
        antecedents.setBorder(
                BorderFactory.createTitledBorder("Antécédents du patient")
        );

        JPanel formulaire = new JPanel(new GridLayout(0, 1, 5, 5));

        formulaire.add(new JLabel("Choisir un antécédent :"));
        formulaire.add(comboAntecedents);

        formulaire.add(new JLabel("Détails complémentaires :"));
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);
        formulaire.add(new JScrollPane(txtDetails));

        JButton btnAjouter = new JButton("Ajouter au patient");
        btnAjouter.addActionListener(e -> ajouterAntecedent());

        formulaire.add(btnAjouter);

        antecedents.add(formulaire, BorderLayout.NORTH);

        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableau.removeColumn(tableau.getColumnModel().getColumn(0));

        antecedents.add(new JScrollPane(tableau), BorderLayout.CENTER);

        centre.add(dossier);
        centre.add(Box.createVerticalStrut(10));
        centre.add(antecedents);

        add(centre, BorderLayout.CENTER);

        comboPatients.addActionListener(e -> chargerDossierPatient());
    }

    public void charger() {
        chargerPatients();
        chargerAntecedents();
        chargerDossierPatient();
    }

    private void chargerPatients() {

        comboPatients.removeAllItems();

        String sql = """
                SELECT id, nom, prenom
                FROM patient
                ORDER BY nom, prenom
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                comboPatients.addItem(
                        new PatientItem(
                                rs.getLong("id"),
                                rs.getString("prenom"),
                                rs.getString("nom")
                        )
                );
            }

        } catch (SQLException e) {
            afficherErreur("Erreur lors du chargement des patients", e);
        }
    }

    private void chargerAntecedents() {

        comboAntecedents.removeAllItems();

        String sql = """
                SELECT id, nom AS libelle, categorie
                FROM antecedent
                ORDER BY nom
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                comboAntecedents.addItem(
                        new AntecedentItem(
                                rs.getLong("id"),
                                rs.getString("libelle"),
                                rs.getString("categorie")
                        )
                );
            }

        } catch (SQLException e) {
            afficherErreur("Erreur lors du chargement des antécédents", e);
        }
    }

    private void chargerDossierPatient() {

        PatientItem patient =
                (PatientItem) comboPatients.getSelectedItem();

        modele.setRowCount(0);
        txtObservations.setText("");
        txtDetails.setText("");

        if (patient == null) {
            return;
        }

        String sql = """
                SELECT observations
                FROM dossiermedical
                WHERE patient_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, patient.id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtObservations.setText(
                            rs.getString("observations")
                    );
                }
            }

            chargerAntecedentsPatient(patient.id);

        } catch (SQLException e) {
            afficherErreur("Erreur lors du chargement du dossier", e);
        }
    }

    private void enregistrerDossier() {

        PatientItem patient =
                (PatientItem) comboPatients.getSelectedItem();

        if (patient == null) {
            JOptionPane.showMessageDialog(
                    this, "Sélectionnez un patient."
            );
            return;
        }

        String sql = """
                INSERT INTO dossiermedical
                    (patient_id, date_creation, observations)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    observations = VALUES(observations)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, patient.id);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.setString(3, txtObservations.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Dossier médical enregistré avec succès."
            );

        } catch (SQLException e) {
            afficherErreur("Impossible d'enregistrer le dossier", e);
        }
    }

    private void ajouterAntecedent() {

        PatientItem patient =
                (PatientItem) comboPatients.getSelectedItem();

        AntecedentItem antecedent =
                (AntecedentItem) comboAntecedents.getSelectedItem();

        if (patient == null || antecedent == null) {
            JOptionPane.showMessageDialog(
                    this, "Sélectionnez un patient et un antécédent."
            );
            return;
        }

        String sql = """
                INSERT INTO patient_antecedent
                    (patient_id, antecedent_id, date_ajout, details)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, patient.id);
            ps.setLong(2, antecedent.id);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setString(4, txtDetails.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Antécédent ajouté au dossier du patient."
            );

            txtDetails.setText("");
            chargerAntecedentsPatient(patient.id);

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(
                    this, "Cet antécédent est déjà associé à ce patient."
            );

        } catch (SQLException e) {
            afficherErreur("Impossible d'ajouter cet antécédent", e);
        }
    }

    private void chargerAntecedentsPatient(Long idPatient) {

        modele.setRowCount(0);

        String sql = """
                SELECT pa.id, a.nom AS libelle, a.categorie,
                       pa.date_ajout, pa.details
                FROM patient_antecedent pa
                INNER JOIN antecedent a
                    ON a.id = pa.antecedent_id
                WHERE pa.patient_id = ?
                ORDER BY pa.date_ajout DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, idPatient);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    modele.addRow(new Object[]{
                            rs.getLong("id"),
                            rs.getString("libelle"),
                            rs.getString("categorie"),
                            rs.getDate("date_ajout"),
                            rs.getString("details")
                    });
                }
            }

        } catch (SQLException e) {
            afficherErreur("Erreur lors du chargement des antécédents", e);
        }
    }

    private void afficherErreur(String message, Exception e) {
        JOptionPane.showMessageDialog(
                this,
                message + "\n" + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class PatientItem {
        private final Long id;
        private final String prenom;
        private final String nom;

        private PatientItem(Long id, String prenom, String nom) {
            this.id = id;
            this.prenom = prenom;
            this.nom = nom;
        }

        @Override
        public String toString() {
            return prenom + " " + nom + " (ID: " + id + ")";
        }
    }

    private static class AntecedentItem {
        private final Long id;
        private final String libelle;
        private final String categorie;

        private AntecedentItem(Long id, String libelle, String categorie) {
            this.id = id;
            this.libelle = libelle;
            this.categorie = categorie;
        }

        @Override
        public String toString() {
            return libelle + " - " + categorie;
        }
    }
}
