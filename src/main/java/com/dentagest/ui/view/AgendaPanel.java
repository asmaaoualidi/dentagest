
package com.dentagest.ui.view;

import com.dentagest.config.ApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AgendaPanel extends JPanel {

    private final Connection connection;

    private final JComboBox<PatientItem> patientCombo = new JComboBox<>();
    private final JComboBox<MedecinItem> medecinCombo = new JComboBox<>();

    private final JTextField dateField =
            new JTextField(LocalDate.now().plusDays(1).toString());

    private final JTextField heureField = new JTextField("09:00");
    private final JTextField motifField = new JTextField();

    private Long rendezVousSelectionne = null;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "ID", "Patient ID", "Médecin ID",
                    "Patient", "Médecin", "Date",
                    "Heure", "Motif", "Statut"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tableau = new JTable(model);

    public AgendaPanel() {
        connection = ApplicationContext.getInstance().getConnection();

        construireInterface();
        chargerPatients();
        chargerMedecins();
        chargerRendezVous();
    }

    private void construireInterface() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Gestion des rendez-vous");
        titre.setFont(new Font("Arial", Font.BOLD, 25));
        titre.setForeground(new Color(30, 65, 110));

        JLabel description = new JLabel(
                "Planifier, consulter et gérer les rendez-vous du cabinet"
        );

        JPanel entete = new JPanel(new GridLayout(2, 1, 5, 5));
        entete.setOpaque(false);
        entete.add(titre);
        entete.add(description);

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 12, 10));
        formulaire.setBorder(BorderFactory.createTitledBorder(
                "Informations du rendez-vous"
        ));
        formulaire.setBackground(Color.WHITE);

        formulaire.add(new JLabel("Patient :"));
        formulaire.add(patientCombo);

        formulaire.add(new JLabel("Médecin :"));
        formulaire.add(medecinCombo);

        formulaire.add(new JLabel("Date (AAAA-MM-JJ) :"));
        formulaire.add(dateField);

        formulaire.add(new JLabel("Heure (HH:MM) :"));
        formulaire.add(heureField);

        formulaire.add(new JLabel("Motif :"));
        formulaire.add(motifField);

        JButton ajouterButton = new JButton("Nouveau rendez-vous");
        ajouterButton.addActionListener(e -> ajouterRendezVous());

        JButton modifierButton = new JButton("Modifier la sélection");
        modifierButton.addActionListener(e -> modifierRendezVous());

        JButton annulerButton = new JButton("Annuler le rendez-vous");
        annulerButton.addActionListener(e -> annulerRendezVous());

        JButton detailsButton = new JButton("Voir les détails");
        detailsButton.addActionListener(e -> afficherDetails());

        JButton actualiserButton = new JButton("Actualiser");
        actualiserButton.addActionListener(e -> chargerRendezVous());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.setOpaque(false);
        boutons.add(ajouterButton);
        boutons.add(modifierButton);
        boutons.add(annulerButton);
        boutons.add(detailsButton);
        boutons.add(actualiserButton);

        JPanel haut = new JPanel(new BorderLayout(10, 12));
        haut.setOpaque(false);
        haut.add(entete, BorderLayout.NORTH);
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);

        tableau.setRowHeight(30);
        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableau.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaireDepuisSelection();
            }
        });

        tableau.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    afficherDetails();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tableau);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Liste des rendez-vous"
        ));

        add(haut, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        masquerColonne(0);
        masquerColonne(1);
        masquerColonne(2);
    }

    private void masquerColonne(int index) {
        tableau.getColumnModel().getColumn(index).setMinWidth(0);
        tableau.getColumnModel().getColumn(index).setMaxWidth(0);
        tableau.getColumnModel().getColumn(index).setWidth(0);
    }

    private void chargerPatients() {

        patientCombo.removeAllItems();

        String sql = """
                SELECT id, nom, prenom
                FROM patient
                ORDER BY nom, prenom
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                patientCombo.addItem(new PatientItem(
                        rs.getLong("id"),
                        rs.getString("nom"),
                        rs.getString("prenom")
                ));
            }

        } catch (SQLException e) {
            afficherErreur("Impossible de charger les patients.", e);
        }
    }

    private void chargerMedecins() {

        medecinCombo.removeAllItems();

        String sql = """
                SELECT m.id, u.nom, u.prenom
                FROM medecin m
                INNER JOIN `user` u ON u.id = m.id
                ORDER BY u.nom, u.prenom
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                medecinCombo.addItem(new MedecinItem(
                        rs.getLong("id"),
                        rs.getString("nom"),
                        rs.getString("prenom")
                ));
            }

        } catch (SQLException e) {
            afficherErreur("Impossible de charger les médecins.", e);
        }
    }

    public void chargerRendezVous() {

        model.setRowCount(0);
        rendezVousSelectionne = null;

        String sql = """
                SELECT r.id,
                       r.patient_id,
                       r.medecin_id,
                       p.nom AS patient_nom,
                       p.prenom AS patient_prenom,
                       u.nom AS medecin_nom,
                       u.prenom AS medecin_prenom,
                       r.date_heure,
                       r.motif,
                       r.statut
                FROM rendez_vous r
                INNER JOIN patient p ON p.id = r.patient_id
                INNER JOIN medecin m ON m.id = r.medecin_id
                INNER JOIN `user` u ON u.id = m.id
                ORDER BY r.date_heure
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LocalDateTime dateHeure =
                        rs.getTimestamp("date_heure").toLocalDateTime();

                model.addRow(new Object[]{
                        rs.getLong("id"),
                        rs.getLong("patient_id"),
                        rs.getLong("medecin_id"),
                        rs.getString("patient_prenom") + " "
                                + rs.getString("patient_nom"),
                        rs.getString("medecin_prenom") + " "
                                + rs.getString("medecin_nom"),
                        dateHeure.toLocalDate(),
                        dateHeure.toLocalTime().format(
                                DateTimeFormatter.ofPattern("HH:mm")
                        ),
                        rs.getString("motif"),
                        rs.getString("statut")
                });
            }

        } catch (SQLException e) {
            afficherErreur("Impossible de charger les rendez-vous.", e);
        }
    }

    private void ajouterRendezVous() {

        PatientItem patient =
                (PatientItem) patientCombo.getSelectedItem();

        MedecinItem medecin =
                (MedecinItem) medecinCombo.getSelectedItem();

        if (patient == null || medecin == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Il faut au moins un patient et un médecin enregistrés."
            );
            return;
        }

        LocalDateTime dateHeure = lireDateHeure();

        if (dateHeure == null) {
            return;
        }

        if (dateHeure.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(
                    this,
                    "La date et l'heure doivent être dans le futur."
            );
            return;
        }

        if (creneauOccupe(medecin.id, dateHeure, null)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ce médecin possède déjà un rendez-vous à cette date et heure."
            );
            return;
        }

        String sql = """
                INSERT INTO rendez_vous
                (patient_id, medecin_id, date_heure, motif, statut)
                VALUES (?, ?, ?, ?, 'PLANIFIE')
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, patient.id);
            ps.setLong(2, medecin.id);
            ps.setTimestamp(3, Timestamp.valueOf(dateHeure));
            ps.setString(4, motifField.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Rendez-vous enregistré avec succès."
            );

            reinitialiserFormulaire();
            chargerRendezVous();

        } catch (SQLException e) {
            afficherErreur("Impossible d'enregistrer le rendez-vous.", e);
        }
    }

    private void modifierRendezVous() {

        if (rendezVousSelectionne == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sélectionne d'abord un rendez-vous dans le tableau."
            );
            return;
        }

        PatientItem patient =
                (PatientItem) patientCombo.getSelectedItem();

        MedecinItem medecin =
                (MedecinItem) medecinCombo.getSelectedItem();

        if (patient == null || medecin == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sélectionne un patient et un médecin."
            );
            return;
        }

        LocalDateTime dateHeure = lireDateHeure();

        if (dateHeure == null) {
            return;
        }

        if (dateHeure.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(
                    this,
                    "La date et l'heure doivent être dans le futur."
            );
            return;
        }

        if (creneauOccupe(
                medecin.id, dateHeure, rendezVousSelectionne
        )) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ce médecin possède déjà un rendez-vous à cette date et heure."
            );
            return;
        }

        String sql = """
                UPDATE rendez_vous
                SET patient_id = ?,
                    medecin_id = ?,
                    date_heure = ?,
                    motif = ?
                WHERE id = ?
                  AND statut <> 'ANNULE'
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, patient.id);
            ps.setLong(2, medecin.id);
            ps.setTimestamp(3, Timestamp.valueOf(dateHeure));
            ps.setString(4, motifField.getText().trim());
            ps.setLong(5, rendezVousSelectionne);

            int lignes = ps.executeUpdate();

            if (lignes > 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Rendez-vous modifié avec succès."
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Ce rendez-vous n'existe plus ou a été annulé."
                );
            }

            reinitialiserFormulaire();
            chargerRendezVous();

        } catch (SQLException e) {
            afficherErreur("Impossible de modifier le rendez-vous.", e);
        }
    }

    private boolean creneauOccupe(
            long medecinId,
            LocalDateTime dateHeure,
            Long idExclu
    ) {

        String sql = """
                SELECT COUNT(*)
                FROM rendez_vous
                WHERE medecin_id = ?
                  AND date_heure = ?
                  AND statut <> 'ANNULE'
                  AND (? IS NULL OR id <> ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, medecinId);
            ps.setTimestamp(2, Timestamp.valueOf(dateHeure));

            if (idExclu == null) {
                ps.setNull(3, Types.BIGINT);
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(3, idExclu);
                ps.setLong(4, idExclu);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            afficherErreur("Impossible de vérifier la disponibilité.", e);
            return true;
        }
    }

    private void annulerRendezVous() {

        if (rendezVousSelectionne == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sélectionne d'abord un rendez-vous."
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Veux-tu vraiment annuler ce rendez-vous ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = """
                UPDATE rendez_vous
                SET statut = 'ANNULE'
                WHERE id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, rendezVousSelectionne);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Le rendez-vous a été annulé."
            );

            reinitialiserFormulaire();
            chargerRendezVous();

        } catch (SQLException e) {
            afficherErreur("Impossible d'annuler le rendez-vous.", e);
        }
    }

    private void afficherDetails() {

        int ligne = tableau.getSelectedRow();

        if (ligne == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sélectionne un rendez-vous dans le tableau."
            );
            return;
        }

        String details = """
                Patient : %s
                Médecin : %s
                Date : %s
                Heure : %s
                Motif : %s
                Statut : %s
                """.formatted(
                model.getValueAt(ligne, 3),
                model.getValueAt(ligne, 4),
                model.getValueAt(ligne, 5),
                model.getValueAt(ligne, 6),
                model.getValueAt(ligne, 7),
                model.getValueAt(ligne, 8)
        );

        JOptionPane.showMessageDialog(
                this,
                details,
                "Détails du rendez-vous",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void remplirFormulaireDepuisSelection() {

        int ligne = tableau.getSelectedRow();

        if (ligne == -1) {
            return;
        }

        rendezVousSelectionne =
                ((Number) model.getValueAt(ligne, 0)).longValue();

        long patientId =
                ((Number) model.getValueAt(ligne, 1)).longValue();

        long medecinId =
                ((Number) model.getValueAt(ligne, 2)).longValue();

        selectionnerPatient(patientId);
        selectionnerMedecin(medecinId);

        dateField.setText(model.getValueAt(ligne, 5).toString());
        heureField.setText(model.getValueAt(ligne, 6).toString());
        motifField.setText(String.valueOf(model.getValueAt(ligne, 7)));
    }

    private void selectionnerPatient(long id) {
        for (int i = 0; i < patientCombo.getItemCount(); i++) {
            PatientItem item = patientCombo.getItemAt(i);
            if (item.id == id) {
                patientCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectionnerMedecin(long id) {
        for (int i = 0; i < medecinCombo.getItemCount(); i++) {
            MedecinItem item = medecinCombo.getItemAt(i);
            if (item.id == id) {
                medecinCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private LocalDateTime lireDateHeure() {

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            java.time.LocalTime heure =
                    java.time.LocalTime.parse(heureField.getText().trim());

            return LocalDateTime.of(date, heure);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vérifie la date (AAAA-MM-JJ) et l'heure (HH:MM)."
            );
            return null;
        }
    }

    private void reinitialiserFormulaire() {
        rendezVousSelectionne = null;
        tableau.clearSelection();
        dateField.setText(LocalDate.now().plusDays(1).toString());
        heureField.setText("09:00");
        motifField.setText("");
    }

    private void afficherErreur(String message, Exception e) {
        JOptionPane.showMessageDialog(
                this,
                message + "\nDétail : " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class PatientItem {
        private final long id;
        private final String nom;
        private final String prenom;

        private PatientItem(long id, String nom, String prenom) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
        }

        @Override
        public String toString() {
            return prenom + " " + nom;
        }
    }

    private static class MedecinItem {
        private final long id;
        private final String nom;
        private final String prenom;

        private MedecinItem(long id, String nom, String prenom) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
        }

        @Override
        public String toString() {
            return prenom + " " + nom;
        }
    }
}
