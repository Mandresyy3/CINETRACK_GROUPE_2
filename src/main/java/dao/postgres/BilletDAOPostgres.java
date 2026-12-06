package dao.postgres;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import Modele.Billet;
import dao.BilletDAO;
import Connexion.DatabaseConnection;

public class BilletDAOPostgres extends DatabaseConnection implements BilletDAO {

    @Override
    public List<Billet> findByReservation(int idReservation) {
        List<Billet> liste = new ArrayList<>();
        String sql = "SELECT b.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure "
                + "FROM billets b "
                + "JOIN reservations r ON r.id = b.idreservation "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "WHERE b.idreservation = ? "
                + "ORDER BY b.id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idReservation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapResultSetComplet(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    @Override
    public Billet findByNumero(String numero) {
        String sql = "SELECT b.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure "
                + "FROM billets b "
                + "JOIN reservations r ON r.id = b.idreservation "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "WHERE b.numero = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetComplet(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Billet mapResultSetComplet(ResultSet rs) throws SQLException {
        Billet b = new Billet();
        b.setId(rs.getInt("id"));
        b.setIdReservation(rs.getInt("idreservation"));
        b.setNumero(rs.getString("numero"));
        b.setQrCode(rs.getString("qr_code"));
        b.setDateEmission(rs.getObject("date_emission", OffsetDateTime.class));

        // Champs joints
        b.setClientNomComplet(rs.getString("client_prenom") + " " + rs.getString("client_nom"));
        b.setFilmTitre(rs.getString("film_titre"));
        b.setSalleNom(rs.getString("salle_nom"));
        b.setDateSeance(rs.getString("dateseance"));
        b.setHeureSeance(rs.getString("heure"));

        return b;
    }
}