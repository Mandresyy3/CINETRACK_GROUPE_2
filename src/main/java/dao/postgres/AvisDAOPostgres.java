package dao.postgres;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import Modele.Avis;
import dao.AvisDAO;
import Connexion.DatabaseConnection;
import util.SessionUtilisateur;

public class AvisDAOPostgres extends DatabaseConnection implements AvisDAO {

    @Override
    public List<Avis> findByFilm(int idFilm) {
        List<Avis> liste = new ArrayList<>();
        String sql = "SELECT a.*, "
                + "f.titre AS film_titre, "
                + "c.nom AS client_nom, c.prenom AS client_prenom "
                + "FROM avis a "
                + "JOIN films f ON f.id = a.idfilm "
                + "JOIN clients c ON c.id = a.idclient "
                + "WHERE a.idfilm = ? "
                + "ORDER BY a.date_avis DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFilm);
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
    public List<Avis> findByClient(int idClient) {
        List<Avis> liste = new ArrayList<>();
        String sql = "SELECT a.*, "
                + "f.titre AS film_titre, "
                + "c.nom AS client_nom, c.prenom AS client_prenom "
                + "FROM avis a "
                + "JOIN films f ON f.id = a.idfilm "
                + "JOIN clients c ON c.id = a.idclient "
                + "WHERE a.idclient = ? "
                + "ORDER BY a.date_avis DESC";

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
    public Avis findByFilmAndClient(int idFilm, int idClient) {
        String sql = "SELECT a.*, "
                + "f.titre AS film_titre, "
                + "c.nom AS client_nom, c.prenom AS client_prenom "
                + "FROM avis a "
                + "JOIN films f ON f.id = a.idfilm "
                + "JOIN clients c ON c.id = a.idclient "
                + "WHERE a.idfilm = ? AND a.idclient = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFilm);
            ps.setInt(2, idClient);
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

    @Override
    public boolean ajouter(Avis avis) {
        String sql = "INSERT INTO avis (idfilm, idclient, note, commentaire) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setInt(1, avis.getIdFilm());
            ps.setInt(2, avis.getIdClient());
            ps.setInt(3, avis.getNote());
            ps.setString(4, avis.getCommentaire());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        avis.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean modifier(Avis avis) {
        String sql = "UPDATE avis SET note = ?, commentaire = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setInt(1, avis.getNote());
            ps.setString(2, avis.getCommentaire());
            ps.setInt(3, avis.getId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM avis WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public double calculerMoyenneFilm(int idFilm) {
        String sql = "SELECT AVG(note)::numeric(3,1) FROM avis WHERE idfilm = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFilm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public int compterAvisFilm(int idFilm) {
        String sql = "SELECT COUNT(*) FROM avis WHERE idfilm = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFilm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Avis mapResultSetComplet(ResultSet rs) throws SQLException {
        Avis a = new Avis();
        a.setId(rs.getInt("id"));
        a.setIdFilm(rs.getInt("idfilm"));
        a.setIdClient(rs.getInt("idclient"));
        a.setNote(rs.getInt("note"));
        a.setCommentaire(rs.getString("commentaire"));
        a.setDateAvis(rs.getObject("date_avis", OffsetDateTime.class));

        // Champs joints
        a.setFilmTitre(rs.getString("film_titre"));
        a.setClientNomComplet(rs.getString("client_prenom") + " " + rs.getString("client_nom"));

        return a;
    }
}