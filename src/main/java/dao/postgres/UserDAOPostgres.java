package dao.postgres;

import java.util.ArrayList;
import java.util.List;

import Connexion.DatabaseConnection;
import Modele.UserModele;
import dao.UserDAO;
import util.SessionUtilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class UserDAOPostgres extends DatabaseConnection implements UserDAO {
    // objet pour hasher les mots de passe

    public UserDAOPostgres() {
    }

    @Override
    public List<UserModele> getAll() {
        String sql = "SELECT * FROM utilisateur";

        List<UserModele> users = new ArrayList<>();

        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(new UserModele(
                        rs.getString("login"),
                        "",
                        rs.getBoolean("admin"),
                        rs.getBoolean("gestionnaire"),
                        rs.getInt("id")));
            }

            return users;
        } catch (Exception e) {
            System.err.println("Erreur chargement utilisateurs : " + e.getMessage());
        }
        return new ArrayList<>();

    }

    @Override
    public boolean ajouter(UserModele user) {

        String sql = "INSERT INTO utilisateur (login,motdepasse,admin,gestionnaire) VALUES (?,?,?,?)";

        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            super.changeUserID(c, SessionUtilisateur.getUserId());

            // Mot de passe en clair (sans hachage)
            stmt.setString(1, user.getUserName());
            stmt.setString(2, user.getMp());
            stmt.setBoolean(3, user.isAdmin());
            stmt.setBoolean(4, user.isGestionnaire());
            return stmt.executeUpdate() > 0;
        } catch (SQLException sqle) {
            if ("23505".equals(sqle.getSQLState())) {
                System.err.println("Ce login existe déjà : " + user.getUserName());
            } else {
                System.err.println("Erreur SQL : " + sqle.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean verfier(UserModele user) {
        String sql = "SELECT motdepasse FROM utilisateur WHERE login = ?";

        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, user.getUserName());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String mdpStocke = rs.getString("motdepasse");
                    return user.getMp().equals(mdpStocke);
                }
            }

        } catch (Exception e) {
            System.err.println("ERREUR SQL : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean suprimer(String userName) {
        String sql = "DELETE FROM utilisateur WHERE login = ? AND admin = false";

        try (Connection c = getConnection();
             PreparedStatement pstmt = c.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            super.changeUserID(c , SessionUtilisateur.getUserId());   // <-- ajouté

            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Erreur suppression utilisateur : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean isAdmin(UserModele user) {
        String sql = "SELECT admin FROM utilisateur WHERE login = ?";

        try (Connection c = getConnection();
             PreparedStatement pstmt = c.prepareStatement(sql)) {

            pstmt.setString(1, user.getUserName());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getBoolean("admin");
            }

        } catch (Exception e) {
            System.out.println("non + " + e.getLocalizedMessage());
        }
        return false;
    }

    @Override
    public boolean isGestionnaire(UserModele user) {
        String sql = "SELECT gestionnaire FROM utilisateur WHERE login = ?";

        try (Connection c = getConnection();
             PreparedStatement pstmt = c.prepareStatement(sql)) {

            pstmt.setString(1, user.getUserName());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getBoolean("gestionnaire");
            }

        } catch (Exception e) {
            System.err.println("Erreur lecture du rôle gestionnaire : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean update(UserModele user) {

        // Un compte administrateur n'est jamais modifiable ici ; on change le login et le rôle gestionnaire
        String sql = "UPDATE utilisateur SET login = ?, gestionnaire = ? WHERE id = ? AND admin = false";

        try (Connection c = getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, user.getUserName());
            stmt.setBoolean(2, user.isGestionnaire());
            stmt.setInt(3, user.getId());
            super.changeUserID(c , SessionUtilisateur.getUserId());   // <-- ajouté

            // executeUpdate() renvoie le nombre de lignes impactées
            int rowsAffected = stmt.executeUpdate();

            // On retourne true si au moins une ligne a été mise à jour
            return rowsAffected > 0;

        } catch (Exception e) {
            e.printStackTrace(); // Plus utile pour le débogage que getLocalizedMessage()
            return false;
        }
    }

    @Override
    public int getUserID(UserModele gestionnaire) {
        String sql = "SELECT id FROM utilisateur WHERE login = ?";

        try (Connection c = getConnection();
             PreparedStatement pstmt = c.prepareStatement(sql)) {

            pstmt.setString(1, gestionnaire.getUserName());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (Exception e) {
            System.out.println("non + " + e.getLocalizedMessage());
        }
        return 0;
    }

}