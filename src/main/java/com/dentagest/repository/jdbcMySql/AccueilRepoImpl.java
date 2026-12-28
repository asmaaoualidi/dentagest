package com.dentagest.repository.jdbcMySql;

import com.dentagest.dto.PointGraphiqueDto;
import com.dentagest.dto.RendezVousJourDto;
import com.dentagest.repository.api.AccueilRepo;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AccueilRepoImpl extends BaseRepo implements AccueilRepo {

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter JOUR_COURT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter JOUR_SEMAINE = DateTimeFormatter.ofPattern("EEE d", Locale.FRENCH);

    private record ParJour(LocalDate jour, BigDecimal valeur) { }

    private record ParStatut(String statut, long nombre) { }

    @Override
    public List<RendezVousJourDto> rendezVousDuJour() {
        return sql(() -> Jdbc.query(cx(), "SELECT r.date_heure, CONCAT(p.prenom, ' ', p.nom), "
                + "CONCAT(u.prenom, ' ', u.nom), r.motif, r.statut "
                + "FROM rendez_vous r JOIN patient p ON p.id = r.patient_id "
                + "JOIN medecin m ON m.id = r.medecin_id JOIN `user` u ON u.id = m.id "
                + "WHERE DATE(r.date_heure) = CURDATE() AND r.statut <> 'ANNULE' ORDER BY r.date_heure",
                rs -> new RendezVousJourDto(rs.getTimestamp(1).toLocalDateTime().toLocalTime().format(HEURE),
                        rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5))));
    }

    @Override
    public long nombrePatients() {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT COUNT(*) FROM patient", rs -> rs.getLong(1)).orElse(0L));
    }

    @Override
    public String dernierPatient() {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT CONCAT(prenom, ' ', nom) FROM patient ORDER BY id DESC LIMIT 1",
                rs -> rs.getString(1)).orElse(""));
    }

    @Override
    public BigDecimal soldeCaisse() {
        return sql(() -> Jdbc.sum(cx(), "SELECT COALESCE(SUM(solde), 0) FROM Caisse WHERE statut = 'OUVERTE'"));
    }

    @Override
    public BigDecimal encaisseAujourdhui() {
        return sql(() -> Jdbc.sum(cx(), "SELECT COALESCE(SUM(montant), 0) FROM Paiement "
                + "WHERE DATE(datePaiement) = CURDATE()"));
    }

    @Override
    public BigDecimal resteAEncaisser() {
        return sql(() -> Jdbc.sum(cx(), "SELECT COALESCE(SUM(f.montant - COALESCE((SELECT SUM(p.montant) "
                + "FROM Paiement p WHERE p.facture_id = f.id), 0)), 0) FROM Facture f WHERE f.statut <> 'ANNULEE'"));
    }

    @Override
    public long nombreFacturesNonSoldees() {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT COUNT(*) FROM Facture "
                + "WHERE statut IN ('NON_PAYEE', 'PARTIELLEMENT_PAYEE')", rs -> rs.getLong(1)).orElse(0L));
    }

    @Override
    public List<PointGraphiqueDto> encaissementsSemaine() {
        List<ParJour> lignes = sql(() -> Jdbc.query(cx(), "SELECT DATE(datePaiement), SUM(montant) FROM Paiement "
                + "WHERE DATE(datePaiement) >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) GROUP BY DATE(datePaiement)",
                rs -> new ParJour(rs.getDate(1).toLocalDate(), rs.getBigDecimal(2))));
        LocalDate aujourdhui = LocalDate.now();
        List<PointGraphiqueDto> points = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate jour = aujourdhui.minusDays(i);
            BigDecimal total = lignes.stream().filter(l -> l.jour().equals(jour)).map(ParJour::valeur)
                    .findFirst().orElse(BigDecimal.ZERO);
            points.add(new PointGraphiqueDto(jour.toString(), jour.format(JOUR_COURT), total));
        }
        return points;
    }

    @Override
    public List<PointGraphiqueDto> facturesParStatut() {
        List<ParStatut> lignes = sql(() -> Jdbc.query(cx(), "SELECT statut, COUNT(*) FROM Facture "
                + "WHERE statut <> 'ANNULEE' GROUP BY statut",
                rs -> new ParStatut(rs.getString(1), rs.getLong(2))));
        String[][] ordre = {{"PAYEE", "Payée"}, {"PARTIELLEMENT_PAYEE", "Partielle"},
                {"NON_PAYEE", "Non payée"}};
        List<PointGraphiqueDto> points = new ArrayList<>();
        for (String[] statut : ordre) {
            long nombre = lignes.stream().filter(l -> statut[0].equals(l.statut()))
                    .mapToLong(ParStatut::nombre).sum();
            if (nombre > 0) {
                points.add(new PointGraphiqueDto(statut[0], statut[1], BigDecimal.valueOf(nombre)));
            }
        }
        return points;
    }

    @Override
    public List<PointGraphiqueDto> rendezVousSemaine() {
        List<ParJour> lignes = sql(() -> Jdbc.query(cx(), "SELECT DATE(date_heure), COUNT(*) FROM rendez_vous "
                + "WHERE date_heure >= CURDATE() AND date_heure < DATE_ADD(CURDATE(), INTERVAL 7 DAY) "
                + "AND statut <> 'ANNULE' GROUP BY DATE(date_heure)",
                rs -> new ParJour(rs.getDate(1).toLocalDate(), BigDecimal.valueOf(rs.getLong(2)))));
        LocalDate aujourdhui = LocalDate.now();
        List<PointGraphiqueDto> points = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate jour = aujourdhui.plusDays(i);
            BigDecimal nombre = lignes.stream().filter(l -> l.jour().equals(jour)).map(ParJour::valeur)
                    .findFirst().orElse(BigDecimal.ZERO);
            points.add(new PointGraphiqueDto(jour.toString(), jour.format(JOUR_SEMAINE), nombre));
        }
        return points;
    }
}
