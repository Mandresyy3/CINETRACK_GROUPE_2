package dao.postgres;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Connexion.DatabaseConnection;
import Modele.Granularite;
import Modele.StatChiffreAffaires;
import Modele.StatFilm;
import Modele.StatOccupation;
import dao.StatistiquesDAO;
import exceptions.AccesDonneesException;

public class StatistiquesDAOPostgres extends DatabaseConnection implements StatistiquesDAO {

    @Override
    public List<StatFilm> filmsLesPlusReserves(LocalDate debut, LocalDate fin, int limite) {
        String sql = "SELECT f.titre, COUNT(r.id) AS nb_reservations, SUM(r.nb_places) AS nb_places "
                + "FROM reservations r "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "WHERE r.statut = 'CONFIRMEE' AND r.date_reservation::date BETWEEN ? AND ? "
                + "GROUP BY f.id, f.titre "
                + "ORDER BY nb_places DESC, nb_reservations DESC, f.titre "
                + "LIMIT ?";

        List<StatFilm> resultat = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(debut));
            stmt.setDate(2, Date.valueOf(fin));
            stmt.setInt(3, limite);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new StatFilm(
                            rs.getString("titre"),
                            rs.getInt("nb_reservations"),
                            rs.getInt("nb_places")));
                }
            }
        } catch (Exception e) {
            throw erreur("films les plus réservés", e);
        }
        return resultat;
    }

    @Override
    public List<StatOccupation> occupationParSeance(LocalDate debut, LocalDate fin) {
        // La vue v_seance_taux_occupation est créée par db/cinetrack.sql
        String sql = "SELECT film || ' - ' || salle || ' - ' || TO_CHAR(dateseance, 'DD/MM/YYYY') "
                + "       || ' ' || TO_CHAR(heure, 'HH24:MI') AS libelle, "
                + "       capacite, places_vendues, taux_occupation_pct "
                + "FROM v_seance_taux_occupation "
                + "WHERE dateseance BETWEEN ? AND ? "
                + "ORDER BY dateseance, heure, salle";

        List<StatOccupation> resultat = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(debut));
            stmt.setDate(2, Date.valueOf(fin));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new StatOccupation(
                            rs.getString("libelle"),
                            rs.getInt("capacite"),
                            rs.getInt("places_vendues"),
                            rs.getDouble("taux_occupation_pct")));
                }
            }
        } catch (Exception e) {
            throw erreur("taux d'occupation par séance", e);
        }
        return resultat;
    }

    @Override
    public List<StatOccupation> occupationParSalle(LocalDate debut, LocalDate fin) {
        String sql = "SELECT salle AS libelle, "
                + "       SUM(capacite) AS capacite, "
                + "       SUM(places_vendues) AS places_vendues, "
                + "       ROUND(100.0 * SUM(places_vendues) / SUM(capacite), 1) AS taux "
                + "FROM v_seance_taux_occupation "
                + "WHERE dateseance BETWEEN ? AND ? "
                + "GROUP BY salle "
                + "ORDER BY taux DESC, salle";

        List<StatOccupation> resultat = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(debut));
            stmt.setDate(2, Date.valueOf(fin));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new StatOccupation(
                            rs.getString("libelle"),
                            rs.getInt("capacite"),
                            rs.getInt("places_vendues"),
                            rs.getDouble("taux")));
                }
            }
        } catch (Exception e) {
            throw erreur("taux d'occupation par salle", e);
        }
        return resultat;
    }

    @Override
    public List<StatChiffreAffaires> chiffreAffaires(LocalDate debut, LocalDate fin, Granularite granularite) {
        // Le mot-clé de DATE_TRUNC vient d'une liste fermée (jamais d'une saisie) et passe en paramètre.
        String sql = "SELECT DATE_TRUNC(?, r.date_reservation)::date AS debut, "
                + "       COUNT(r.id) AS nb_reservations, "
                + "       SUM(r.nb_places) AS nb_places, "
                + "       SUM(r.montant_total) AS montant "
                + "FROM reservations r "
                + "WHERE r.statut = 'CONFIRMEE' AND r.date_reservation::date BETWEEN ? AND ? "
                + "GROUP BY 1 "
                + "ORDER BY 1";

        List<StatChiffreAffaires> resultat = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, motCleSql(granularite));
            stmt.setDate(2, Date.valueOf(debut));
            stmt.setDate(3, Date.valueOf(fin));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new StatChiffreAffaires(
                            rs.getDate("debut").toLocalDate(),
                            rs.getInt("nb_reservations"),
                            rs.getInt("nb_places"),
                            rs.getBigDecimal("montant")));
                }
            }
        } catch (Exception e) {
            throw erreur("chiffre d'affaires", e);
        }
        return resultat;
    }

    private String motCleSql(Granularite granularite) {
        return switch (granularite) {
            case JOUR -> "day";
            case SEMAINE -> "week";
            case MOIS -> "month";
        };
    }

    /** Traduit une erreur technique en exception métier lisible (jamais de SQLException jusqu'au contrôleur). */
    private AccesDonneesException erreur(String statistique, Exception cause) {
        System.err.println("Erreur statistiques (" + statistique + ") : " + cause.getMessage());
        return new AccesDonneesException("Lecture des statistiques impossible (" + statistique + ").");
    }
}