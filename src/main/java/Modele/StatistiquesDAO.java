package Modele;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import Connexion.DataBaseConn;

/**
 * Requêtes de lecture pour la page des statistiques.
 * Places vendues d'une séance = capacité de la salle - places disponibles (jamais négatif).
 */
public class StatistiquesDAO extends DataBaseConn {

    private static final String VENDUES = "GREATEST(sa.capacite - s.placesdispo, 0)";

    public StatistiquesGlobales globales() {
        String sql = "SELECT (SELECT COUNT(*) FROM films) AS nb_films, "
                + "(SELECT COUNT(*) FROM salles) AS nb_salles, "
                + "COUNT(s.id) AS nb_seances, "
                + "COUNT(s.id) FILTER (WHERE s.dateseance >= CURRENT_DATE) AS nb_a_venir, "
                + "COALESCE(SUM(" + VENDUES + "), 0) AS vendues, "
                + "COALESCE(ROUND(100.0 * SUM(" + VENDUES + ") / NULLIF(SUM(sa.capacite), 0), 1), 0) AS taux, "
                + "COALESCE((SELECT ROUND(AVG(note), 1) FROM films), 0) AS note_moyenne "
                + "FROM seances s JOIN salles sa ON sa.id = s.idsalle";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new StatistiquesGlobales(
                        rs.getInt("nb_films"),
                        rs.getInt("nb_salles"),
                        rs.getInt("nb_seances"),
                        rs.getInt("nb_a_venir"),
                        rs.getLong("vendues"),
                        rs.getDouble("taux"),
                        rs.getDouble("note_moyenne"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new StatistiquesGlobales(0, 0, 0, 0, 0, 0, 0);
    }

    /** Une ligne par film : titre, genre, nb séances, places vendues, taux de remplissage (%). */
    public List<Object[]> parFilm() {
        String sql = "SELECT f.titre, COALESCE(f.genre, '-') AS genre, COUNT(s.id) AS nb_seances, "
                + "COALESCE(SUM(" + VENDUES + "), 0) AS vendues, "
                + "COALESCE(ROUND(100.0 * SUM(" + VENDUES + ") / NULLIF(SUM(sa.capacite), 0), 1), 0) AS taux "
                + "FROM films f "
                + "LEFT JOIN seances s ON s.idfilm = f.id "
                + "LEFT JOIN salles sa ON sa.id = s.idsalle "
                + "GROUP BY f.id, f.titre, f.genre "
                + "ORDER BY vendues DESC, f.titre";
        return lignes(sql);
    }

    /** Une ligne par salle : nom, capacité, nb séances, places vendues, taux de remplissage (%). */
    public List<Object[]> parSalle() {
        String sql = "SELECT sa.nom, sa.capacite, COUNT(s.id) AS nb_seances, "
                + "COALESCE(SUM(" + VENDUES + "), 0) AS vendues, "
                + "COALESCE(ROUND(100.0 * SUM(" + VENDUES + ") / NULLIF(SUM(sa.capacite), 0), 1), 0) AS taux "
                + "FROM salles sa "
                + "LEFT JOIN seances s ON s.idsalle = sa.id "
                + "GROUP BY sa.id, sa.nom, sa.capacite "
                + "ORDER BY vendues DESC, sa.nom";
        return lignes(sql);
    }

    private List<Object[]> lignes(String sql) {
        List<Object[]> liste = new ArrayList<>();

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int nbCol = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] ligne = new Object[nbCol];
                for (int i = 0; i < nbCol; i++) {
                    ligne[i] = rs.getObject(i + 1);
                }
                liste.add(ligne);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }
}