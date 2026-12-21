
package com.dentagest.ui.view;

import com.dentagest.config.ApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AgendaPanel extends JPanel {

    private final Connection connection;
    private final CalendrierPanel calendrierPanel;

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

        calendrierPanel = new CalendrierPanel(
                this::preparerNouveauRendezVous,
                this::ouvrirRendezVous
        );

        construireInterface();

        chargerPatients();
        chargerMedecins();
        chargerRendezVous();
    }

    private void construireInterface() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel titre = new JLabel("Agenda et rendez-vous");
        titre.setFont(new Font("Arial", Font.BOLD, 23));
        titre.setForeground(new Color(30, 65, 110));

        JLabel description = new JLabel(
                "Consultez le calendrier et gérez les rendez-vous du cabinet"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel entete = new JPanel(new GridLayout(2, 1, 3, 3));
        entete.setOpaque(false);
        entete.add(titre);
        entete.add(description);

        JButton nouveauButton = new JButton("+ Nouveau rendez-vous");
        nouveauButton.addActionListener(e ->
                preparerNouveauRendezVous(LocalDateTime.now().plusDays(1)
                        .withHour(9).withMinute(0).withSecond(0).withNano(0))
        );

        JButton listeButton = new JButton("Liste des rendez-vous");
        listeButton.addActionListener(e -> afficherListeRendezVous());

        JButton actualiserButton = new JButton("Actualiser");
        actualiserButton.addActionListener(e -> chargerRendezVous());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        actions.setOpaque(false);
        actions.add(nouveauButton);
        actions.add(listeButton);
        actions.add(actualiserButton);

        JPanel haut = new JPanel(new BorderLayout(8, 8));
        haut.setOpaque(false);
        haut.add(entete, BorderLayout.CENTER);
        haut.add(actions, BorderLayout.EAST);

        add(haut, BorderLayout.NORTH);
        add(calendrierPanel, BorderLayout.CENTER);
    }

    public void preparerNouveauRendezVous(LocalDateTime dateHeure) {
        reinitialiserFormulaire();

        dateField.setText(dateHeure.toLocalDate().toString());
        heureField.setText(dateHeure.toLocalTime().format(
                DateTimeFormatter.ofPattern("HH:mm")
        ));

        afficherFormulaire(false);
    }

    private void afficherFormulaire(boolean modification) {
        JPanel formulaire = new JPanel(new GridLayout(0, 2, 10, 10));
        formulaire.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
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

        Window parent = SwingUtilities.getWindowAncestor(this);
        JDialog dialogue = new JDialog(
                parent,
                modification ? "Modifier le rendez-vous" : "Nouveau rendez-vous",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        JButton enregistrerButton = new JButton(
                modification ? "Enregistrer les modifications" : "Enregistrer"
        );
        JButton fermerButton = new JButton("Fermer");

        enregistrerButton.addActionListener(e -> {
            boolean succes = enregistrerRendezVous(modification);
            if (succes) {
                dialogue.dispose();
            }
        });

        fermerButton.addActionListener(e -> dialogue.dispose());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(fermerButton);
        boutons.add(enregistrerButton);

        dialogue.setLayout(new BorderLayout(8, 8));
        dialogue.add(formulaire, BorderLayout.CENTER);
        dialogue.add(boutons, BorderLayout.SOUTH);
        dialogue.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogue.setSize(520, 330);
        dialogue.setResizable(false);
        dialogue.setLocationRelativeTo(this);
        dialogue.setVisible(true);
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
                        rs.getString("patient_prenom") + " " +
                                rs.getString("patient_nom"),
                        rs.getString("medecin_prenom") + " " +
                                rs.getString("medecin_nom"),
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

        calendrierPanel.afficherCalendrier();
    }

    private boolean enregistrerRendezVous(boolean modification) {
        PatientItem patient = (PatientItem) patientCombo.getSelectedItem();
        MedecinItem medecin = (MedecinItem) medecinCombo.getSelectedItem();

        if (patient == null || medecin == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Il faut au moins un patient et un médecin enregistrés."
            );
            return false;
        }

        LocalDateTime dateHeure = lireDateHeure();
        if (dateHeure == null) {
            return false;
        }

        if (dateHeure.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(
                    this,
                    "La date et l'heure doivent être dans le futur."
            );
            return false;
        }

        if (creneauOccupe(
                medecin.id,
                dateHeure,
                modification ? rendezVousSelectionne : null
        )) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ce médecin possède déjà un rendez-vous à cette date et heure."
            );
            return false;
        }

        String sql;
        if (modification) {
            sql = """
                    UPDATE rendez_vous
                    SET patient_id = ?,
                        medecin_id = ?,
                        date_heure = ?,
                        motif = ?
                    WHERE id = ?
                      AND statut <> 'ANNULE'
                    """;
        } else {
            sql = """
                    INSERT INTO rendez_vous
                    (patient_id, medecin_id, date_heure, motif, statut)
                    VALUES (?, ?, ?, ?, 'PLANIFIE')
                    """;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patient.id);
            ps.setLong(2, medecin.id);
            ps.setTimestamp(3, Timestamp.valueOf(dateHeure));
            ps.setString(4, motifField.getText().trim());

            if (modification) {
                ps.setLong(5, rendezVousSelectionne);
            }

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ce rendez-vous n'existe plus ou a été annulé."
                );
                return false;
            }

            JOptionPane.showMessageDialog(
                    this,
                    modification
                            ? "Rendez-vous modifié avec succès."
                            : "Rendez-vous enregistré avec succès."
            );

            reinitialiserFormulaire();
            chargerRendezVous();
            return true;

        } catch (SQLException e) {
            afficherErreur(
                    modification
                            ? "Impossible de modifier le rendez-vous."
                            : "Impossible d'enregistrer le rendez-vous.",
                    e
            );
            return false;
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

    private void ouvrirRendezVous(Long id) {
        RendezVousData rdv = chargerRendezVousParId(id);

        if (rdv == null) {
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
                rdv.patient,
                rdv.medecin,
                rdv.dateHeure.toLocalDate(),
                rdv.dateHeure.toLocalTime().format(
                        DateTimeFormatter.ofPattern("HH:mm")
                ),
                rdv.motif,
                rdv.statut
        );

        Object[] options = rdv.statut.equalsIgnoreCase("ANNULE")
                ? new Object[]{"Fermer"}
                : new Object[]{"Modifier", "Annuler le rendez-vous", "Fermer"};

        int choix = JOptionPane.showOptionDialog(
                this,
                details,
                "Détails du rendez-vous",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (rdv.statut.equalsIgnoreCase("ANNULE")) {
            return;
        }

        if (choix == 0) {
            remplirFormulaire(rdv);
            afficherFormulaire(true);
        } else if (choix == 1) {
            annulerRendezVous(id);
        }
    }

    private RendezVousData chargerRendezVousParId(Long id) {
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
                WHERE r.id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RendezVousData(
                            rs.getLong("id"),
                            rs.getLong("patient_id"),
                            rs.getLong("medecin_id"),
                            rs.getString("patient_prenom") + " " +
                                    rs.getString("patient_nom"),
                            rs.getString("medecin_prenom") + " " +
                                    rs.getString("medecin_nom"),
                            rs.getTimestamp("date_heure").toLocalDateTime(),
                            rs.getString("motif"),
                            rs.getString("statut")
                    );
                }
            }

        } catch (SQLException e) {
            afficherErreur("Impossible de charger ce rendez-vous.", e);
        }

        return null;
    }

    private void remplirFormulaire(RendezVousData rdv) {
        rendezVousSelectionne = rdv.id;
        selectionnerPatient(rdv.patientId);
        selectionnerMedecin(rdv.medecinId);

        dateField.setText(rdv.dateHeure.toLocalDate().toString());
        heureField.setText(rdv.dateHeure.toLocalTime().format(
                DateTimeFormatter.ofPattern("HH:mm")
        ));
        motifField.setText(rdv.motif == null ? "" : rdv.motif);
    }

    private void annulerRendezVous(Long id) {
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
                  AND statut <> 'ANNULE'
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);

            int lignes = ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    lignes > 0
                            ? "Le rendez-vous a été annulé."
                            : "Ce rendez-vous est déjà annulé ou introuvable."
            );

            chargerRendezVous();

        } catch (SQLException e) {
            afficherErreur("Impossible d'annuler le rendez-vous.", e);
        }
    }

    private void afficherListeRendezVous() {
        chargerRendezVous();

        tableau.setRowHeight(27);
        tableau.setFont(new Font("Arial", Font.PLAIN, 12));
        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableau.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tableau.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tableau.getTableHeader().setReorderingAllowed(false);

        masquerColonne(0);
        masquerColonne(1);
        masquerColonne(2);

        JScrollPane scroll = new JScrollPane(tableau);

        JButton consulterButton = new JButton("Consulter / modifier");
        JButton annulerButton = new JButton("Annuler le rendez-vous");
        JButton fermerButton = new JButton("Fermer");

        JDialog dialogue = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Liste des rendez-vous",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        consulterButton.addActionListener(e -> {
            Long id = getIdSelectionne();
            if (id != null) {
                dialogue.dispose();
                ouvrirRendezVous(id);
            } else {
                JOptionPane.showMessageDialog(
                        dialogue,
                        "Sélectionne un rendez-vous dans la liste."
                );
            }
        });

        annulerButton.addActionListener(e -> {
            Long id = getIdSelectionne();
            if (id != null) {
                annulerRendezVous(id);
            } else {
                JOptionPane.showMessageDialog(
                        dialogue,
                        "Sélectionne un rendez-vous dans la liste."
                );
            }
        });

        fermerButton.addActionListener(e -> dialogue.dispose());

        tableau.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Long id = getIdSelectionne();
                    if (id != null) {
                        dialogue.dispose();
                        ouvrirRendezVous(id);
                    }
                }
            }
        });

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(consulterButton);
        boutons.add(annulerButton);
        boutons.add(fermerButton);

        dialogue.setLayout(new BorderLayout(8, 8));
        dialogue.add(scroll, BorderLayout.CENTER);
        dialogue.add(boutons, BorderLayout.SOUTH);
        dialogue.setSize(950, 430);
        dialogue.setLocationRelativeTo(this);
        dialogue.setVisible(true);
    }

    private Long getIdSelectionne() {
        int ligne = tableau.getSelectedRow();

        if (ligne == -1) {
            return null;
        }

        int ligneModele = tableau.convertRowIndexToModel(ligne);
        return ((Number) model.getValueAt(ligneModele, 0)).longValue();
    }

    private void masquerColonne(int index) {
        if (tableau.getColumnModel().getColumnCount() <= index) {
            return;
        }

        tableau.getColumnModel().getColumn(index).setMinWidth(0);
        tableau.getColumnModel().getColumn(index).setMaxWidth(0);
        tableau.getColumnModel().getColumn(index).setWidth(0);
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
            LocalTime heure = LocalTime.parse(heureField.getText().trim());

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

    private static class RendezVousData {
        private final long id;
        private final long patientId;
        private final long medecinId;
        private final String patient;
        private final String medecin;
        private final LocalDateTime dateHeure;
        private final String motif;
        private final String statut;

        private RendezVousData(
                long id,
                long patientId,
                long medecinId,
                String patient,
                String medecin,
                LocalDateTime dateHeure,
                String motif,
                String statut
        ) {
            this.id = id;
            this.patientId = patientId;
            this.medecinId = medecinId;
            this.patient = patient;
            this.medecin = medecin;
            this.dateHeure = dateHeure;
            this.motif = motif;
            this.statut = statut;
        }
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
