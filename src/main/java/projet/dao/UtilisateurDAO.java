package projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import projet.utils.ConnexionDB;
import projet.utils.PasswordHasher;

import projet.entities.Utilisateur;

public class UtilisateurDAO {
    
    public Utilisateur chkLogin(String login, char[] password) {
        String sql = "SELECT id, login, password, role FROM users WHERE login = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password");
                    boolean ok;
                    if (PasswordHasher.looksLikeHash(stored)) {
                        ok = PasswordHasher.verify(password, stored);
                    } else {
                        // Compat: anciennes BD avec mdp en clair
                        ok = stored != null && stored.equals(new String(password));
                    }
                    if (!ok) {
                        return null;
                    }
                    return new Utilisateur(
                            rs.getInt("id"),
                            rs.getString("login"),
                            null,
                            rs.getString("role"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Utilisateur> listerTout() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT id, login, role FROM users";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                utilisateurs.add(new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("login"),
                        null,
                        rs.getString("role")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return utilisateurs;
    }

    public boolean hasAnyUser() throws SQLException {
        String sql = "SELECT 1 FROM users LIMIT 1";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    public Utilisateur findByLogin(String login) throws SQLException {
        String sql = "SELECT id, login, role FROM users WHERE login = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                            rs.getInt("id"),
                            rs.getString("login"),
                            null,
                            rs.getString("role"));
                }
            }
        }
        return null;
    }

    public void ajouter(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO users (login, password, role) VALUES (?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, PasswordHasher.hash(u.getMotDePasse().toCharArray()));
            ps.setString(3, u.getRole());
            ps.executeUpdate();
        }
    }

    public void modifier(Utilisateur u, boolean updatePassword) throws SQLException {
        if (updatePassword) {
            String sql = "UPDATE users SET login = ?, password = ?, role = ? WHERE id = ?";
            try (Connection conn = ConnexionDB.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getLogin());
                ps.setString(2, PasswordHasher.hash(u.getMotDePasse().toCharArray()));
                ps.setString(3, u.getRole());
                ps.setInt(4, u.getId());
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE users SET login = ?, role = ? WHERE id = ?";
            try (Connection conn = ConnexionDB.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getLogin());
                ps.setString(2, u.getRole());
                ps.setInt(3, u.getId());
                ps.executeUpdate();
            }
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
