
package com.dentagest.ui.view;

import com.dentagest.config.ApplicationContext;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.dentagest.ui.view.CalendrierPanel;

public class CalendrierPanel extends JPanel {

    private final Connection connection;

    private LocalDate debutSemaine =
            LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    private final JLabel titreSemaine = new JLabel("", SwingConstants.CENTER);
    private final JPanel grille = new JPanel();

    private static final int HEURE_DEBUT = 8;
    private static final int HEURE_FIN = 18;

    private static final DateTimeFormatter FORMAT_HEURE =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter FORMAT_JOUR =
            DateTimeFormatter.ofPattern("EEE dd/MM", Locale.FRENCH);

    public CalendrierPanel() {
        connection = ApplicationContext.getInstance().getConnection();

        construireInterface();
        afficherCalendrier();
    }

    private void construireInterface() {

        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Calendrier des rendez-vous");
        titre.setFont(new Font("Arial", Font.BOLD, 25));
        titre.setForeground(new Color(30, 65, 110));

        titreSemaine.setFont(new Font("Arial", Font.BOLD, 16));

        JButton precedent = new JButton("← Semaine précédente");
        JButton suivant = new JButton("Semaine suivante →");
        JButton aujourdHui = new JButton("Aujourd'hui");
        JButton actualiser = new JButton("Actualiser");

        precedent.addActionListener(e -> {
            debutSemaine = debutSemaine.minusWeeks(1);
            afficherCalendrier();
        });

        suivant.addActionListener(e -> {
            debutSemaine = debutSemaine.plusWeeks(1);
            afficherCalendrier();
        });

        aujourdHui.addActionListener(e -> {
            debutSemaine = LocalDate.now()
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            afficherCalendrier();
        });

        actualiser.addActionListener(e -> afficherCalendrier());

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.CENTER));
        navigation.setOpaque(false);
        navigation.add(precedent);
        navigation.add(aujourdHui);
        navigation.add(suivant);
        navigation.add(actualiser);

        JPanel haut = new JPanel(new BorderLayout(8, 8));
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.NORTH);
        haut.add(titreSemaine, BorderLayout.CENTER);
        haut.add(navigation, BorderLayout.SOUTH);

        grille.setLayout(new GridLayout(0, 8, 2, 2));
        grille.setBackground(new Color(220, 225, 232));

        JScrollPane scroll = new JScrollPane(grille);
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        add(haut, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void afficherCalendrier() {

        titreSemaine.setText(
                "Semaine du " +
                        debutSemaine.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                        " au " +
                        debutSemaine.plusDays(6).format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        )
        );

        grille.removeAll();

        List<RendezVous> rendezVous = chargerRendezVous();

        // Première case vide, puis les sept jours.
        grille.add(creerCellule("HEURE", true));

        for (int jour = 0; jour < 7; jour++) {
            LocalDate date = debutSemaine.plusDays(jour);
            String nomJour = date.format(FORMAT_JOUR);
            grille.add(creerCellule(nomJour, true));
        }

        // Créneaux horaires de 08h à 18h.
        for (int heure = HEURE_DEBUT; heure < HEURE_FIN; heure++) {

            grille.add(creerCellule(
                    String.format("%02d:00", heure), true
            ));

            for (int jour = 0; jour < 7; jour++) {

                LocalDate date = debutSemaine.plusDays(jour);

                JPanel cellule = new JPanel();
                cellule.setLayout(new BoxLayout(cellule, BoxLayout.Y_AXIS));
                cellule.setBackground(Color.WHITE);
                cellule.setBorder(new LineBorder(
                        new Color(220, 225, 232)
                ));
                cellule.setPreferredSize(new Dimension(125, 75));
                cellule.setMinimumSize(new Dimension(100, 65));

                for (RendezVous rdv : rendezVous) {

                    if (rdv.dateHeure.toLocalDate().equals(date)
                            && rdv.dateHeure.getHour() == heure) {

                        cellule.add(creerEtiquetteRendezVous(rdv));
                    }
                }

                grille.add(cellule);
            }
        }

        grille.revalidate();
        grille.repaint();
    }

    private List<RendezVous> chargerRendezVous() {

        List<RendezVous> liste = new ArrayList<>();

        LocalDateTime debut = debutSemaine.atStartOfDay();
        LocalDateTime fin = debutSemaine.plusWeeks(1).atStartOfDay();

        String sql = """
                SELECT p.nom AS patient_nom,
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
                WHERE r.date_heure >= ?
                  AND r.date_heure < ?
                  AND r.statut <> 'ANNULE'
                ORDER BY r.date_heure
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(debut));
            ps.setTimestamp(2, Timestamp.valueOf(fin));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("date_heure");

                    liste.add(new RendezVous(
                            timestamp.toLocalDateTime(),
                            rs.getString("patient_prenom") + " "
                                    + rs.getString("patient_nom"),
                            rs.getString("medecin_prenom") + " "
                                    + rs.getString("medecin_nom"),
                            rs.getString("motif"),
                            rs.getString("statut")
                    ));
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erreur de chargement du calendrier :\n" + e.getMessage(),
                    "Erreur MySQL",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return liste;
    }

    private JPanel creerCellule(String texte, boolean entete) {

        JPanel cellule = new JPanel(new BorderLayout());
        cellule.setBackground(
                entete ? new Color(30, 65, 110) : Color.WHITE
        );
        cellule.setBorder(new LineBorder(Color.WHITE));
        cellule.setPreferredSize(new Dimension(125, 38));

        JLabel label = new JLabel(texte, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(entete ? Color.WHITE : Color.BLACK);

        cellule.add(label, BorderLayout.CENTER);
        return cellule;
    }

    private JLabel creerEtiquetteRendezVous(RendezVous rdv) {

        String texte = rdv.dateHeure.toLocalTime().format(FORMAT_HEURE)
                + " - " + rdv.patient;

        JLabel label = new JLabel(texte);
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setOpaque(true);
        label.setBackground(new Color(215, 235, 250));
        label.setForeground(new Color(20, 65, 110));
        label.setBorder(new EmptyBorder(4, 4, 4, 4));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        label.setToolTipText(
                "<html>Patient : " + rdv.patient
                        + "<br>Médecin : " + rdv.medecin
                        + "<br>Motif : " + rdv.motif
                        + "<br>Statut : " + rdv.statut + "</html>"
        );

        return label;
    }

    private static class RendezVous {

        private final LocalDateTime dateHeure;
        private final String patient;
        private final String medecin;
        private final String motif;
        private final String statut;

        private RendezVous(
                LocalDateTime dateHeure,
                String patient,
                String medecin,
                String motif,
                String statut
        ) {
            this.dateHeure = dateHeure;
            this.patient = patient;
            this.medecin = medecin;
            this.motif = motif;
            this.statut = statut;
        }
    }
}
