package dao.postgres;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Modele.Tarif;
import dao.TarifDAO;
import Connexion.DatabaseConnection;
import util.SessionUtilisateur;

public class TarifDAOPostgres extends DatabaseConnection implements TarifDAO {

    @Override
    public List<Tarif> findAll() {
        List<Tarif> liste = new ArrayList<>();
        String sql = "SELECT id, code, libelle, prix_unitaire, actif FROM tarifs ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    @Override
    public List<Tarif> findAllActifs() {
        List<Tarif> liste = new ArrayList<>();
        String sql = "SELECT id, code, libelle, prix_unitaire, actif FROM tarifs WHERE actif = TRUE ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    @Override
    public Tarif findById(int id) {
        String sql = "SELECT id, code, libelle, prix_unitaire, actif FROM tarifs WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Tarif findByCode(String code) {
        String sql = "SELECT id, code, libelle, prix_unitaire, actif FROM tarifs WHERE code = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean ajouter(Tarif tarif) {
        String sql = "INSERT INTO tarifs (code, libelle, prix_unitaire, actif) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setString(1, tarif.getCode());
            ps.setString(2, tarif.getLibelle());
            ps.setDouble(3, tarif.getPrixUnitaire());
            ps.setBoolean(4, tarif.isActif());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        tarif.setId(rs.getInt(1));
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
    public boolean modifier(Tarif tarif) {
        String sql = "UPDATE tarifs SET code = ?, libelle = ?, prix_unitaire = ?, actif = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            super.changeUserID(conn, SessionUtilisateur.getUserId());

            ps.setString(1, tarif.getCode());
            ps.setString(2, tarif.getLibelle());
            ps.setDouble(3, tarif.getPrixUnitaire());
            ps.setBoolean(4, tarif.isActif());
            ps.setInt(5, tarif.getId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM tarifs WHERE id = ?";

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
    public boolean codeExiste(String code, int idExclure) {
        String sql = "SELECT COUNT(*) FROM tarifs WHERE code = ? AND id != ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            ps.setInt(2, idExclure);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private Tarif mapResultSet(ResultSet rs) throws SQLException {
        return new Tarif(
            rs.getInt("id"),
            rs.getString("code"),
            rs.getString("libelle"),
            rs.getDouble("prix_unitaire"),
            rs.getBoolean("actif")
        );
    }
}