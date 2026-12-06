package dao.postgres;

import java.sql.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import Modele.Reservation;
import dao.ReservationDAO;
import Connexion.DatabaseConnection;
import util.SessionUtilisateur;

public class ReservationDAOPostgres extends DatabaseConnection implements ReservationDAO {

    @Override
    public List<Reservation> findAll() {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure, "
                + "t.libelle AS tarif_libelle "
                + "FROM reservations r "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "JOIN tarifs t ON t.id = r.idtarif "
                + "ORDER BY r.date_reservation DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapResultSetComplet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    @Override
    public List<Reservation> findByClient(int idClient) {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure, "
                + "t.libelle AS tarif_libelle "
                + "FROM reservations r "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "JOIN tarifs t ON t.id = r.idtarif "
                + "WHERE r.idclient = ? "
                + "ORDER BY r.date_reservation DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idClient);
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
    public List<Reservation> findBySeance(int idSeance) {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure, "
                + "t.libelle AS tarif_libelle "
                + "FROM reservations r "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "JOIN tarifs t ON t.id = r.idtarif "
                + "WHERE r.idseance = ? "
                + "ORDER BY r.date_reservation DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSeance);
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
    public List<Reservation> findByDateRange(LocalDate debut, LocalDate fin) {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure, "
                + "t.libelle AS tarif_libelle "
                + "FROM reservations r "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "JOIN tarifs t ON t.id = r.idtarif "
                + "WHERE DATE(r.date_reservation) BETWEEN ? AND ? "
                + "ORDER BY r.date_reservation DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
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
    public Reservation findById(int id) {
        String sql = "SELECT r.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure, "
                + "t.libelle AS tarif_libelle "
                + "FROM reservations r "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "JOIN tarifs t ON t.id = r.idtarif "
                + "WHERE r.id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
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

    /**
     * Crée une réservation via la procédure stockée creer_reservation.
     * Retourne un objet Reservation avec l'ID généré et le premier numéro de billet.
     */
    @Override
    public Reservation creer(int idClient, int idSeance, int idTarif, int nbPlaces, int idUtilisateur) {
        String sql = "SELECT * FROM creer_reservation(?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setInt(1, idClient);
            ps.setInt(2, idSeance);
            ps.setInt(3, idTarif);
            ps.setInt(4, nbPlaces);
            ps.setInt(5, idUtilisateur);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Reservation r = new Reservation();
                    r.setId(rs.getInt("id_reservation"));
                    r.setIdClient(idClient);
                    r.setIdSeance(idSeance);
                    r.setIdTarif(idTarif);
                    r.setNbPlaces(nbPlaces);
                    r.setMontantTotal(rs.getDouble("montant_total"));
                    r.setStatut("CONFIRMEE");
                    r.setIdUtilisateur(idUtilisateur);
                    // Le numéro du premier billet est retourné comme référence
                    return r;
                }
            }
        } catch (SQLException e) {
            // Relancer avec message clair
            throw new RuntimeException("Erreur création réservation : " + e.getMessage(), e);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean annuler(int idReservation, int idUtilisateur) {
        String sql = "SELECT annuler_reservation(?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setInt(1, idReservation);
            ps.setInt(2, idUtilisateur);
            ps.execute();
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur annulation réservation : " + e.getMessage(), e);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Reservation> findConfirmeesBySeance(int idSeance) {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, "
                + "c.nom AS client_nom, c.prenom AS client_prenom, "
                + "f.titre AS film_titre, "
                + "sa.nom AS salle_nom, "
                + "s.dateseance, s.heure, "
                + "t.libelle AS tarif_libelle "
                + "FROM reservations r "
                + "JOIN clients c ON c.id = r.idclient "
                + "JOIN seances s ON s.id = r.idseance "
                + "JOIN films f ON f.id = s.idfilm "
                + "JOIN salles sa ON sa.id = s.idsalle "
                + "JOIN tarifs t ON t.id = r.idtarif "
                + "WHERE r.idseance = ? AND r.statut = 'CONFIRMEE' "
                + "ORDER BY r.date_reservation";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSeance);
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

    private Reservation mapResultSetComplet(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setIdClient(rs.getInt("idclient"));
        r.setIdSeance(rs.getInt("idseance"));
        r.setIdTarif(rs.getInt("idtarif"));
        r.setNbPlaces(rs.getInt("nb_places"));
        r.setMontantTotal(rs.getDouble("montant_total"));
        r.setStatut(rs.getString("statut"));
        r.setDateReservation(rs.getObject("date_reservation", OffsetDateTime.class));
        r.setIdUtilisateur(rs.getInt("idutilisateur"));

        // Champs joints
        r.setClientNomComplet(rs.getString("client_prenom") + " " + rs.getString("client_nom"));
        r.setFilmTitre(rs.getString("film_titre"));
        r.setSalleNom(rs.getString("salle_nom"));
        r.setDateSeance(rs.getString("dateseance"));
        r.setHeureSeance(rs.getString("heure"));
        r.setTarifLibelle(rs.getString("tarif_libelle"));

        return r;
    }
}