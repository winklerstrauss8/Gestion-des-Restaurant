package projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import projet.entities.Categorie;
import projet.utils.ConnexionDB;

public class CategorieDAO {
    
    //LISTES DE TOUTES LES CATEGORIES
    public List<Categorie> listerTout() {
        
        List<Categorie> categories = new ArrayList<>();

        String sql = "SELECT * FROM categories";

        try (Connection conn = ConnexionDB.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(new Categorie(
                    rs.getInt("id"),
                    rs.getString("libelle")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    //AJOUTER UNE CATEGORIE
    public void ajouter(Categorie categorie) throws SQLException {
        String sql = "INSERT INTO categories (libelle) VALUES (?)";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie.getLibelle());
            ps.executeUpdate();
        }
    }

    //MODIFIER UNE CATEGORIE
    public void modifier(Categorie categorie) throws SQLException {
        String sql = "UPDATE categories SET libelle = ? WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie.getLibelle());
            ps.setInt(2, categorie.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Categorie trouverParId(int id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Categorie(rs.getInt("id"), rs.getString("libelle"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
