package projet.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import projet.entities.Categorie;
import projet.entities.Produit;
import projet.utils.ConnexionDB;

public class ProduitDAO {
    
    public List<Produit> listerTout() {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT p.*, c.libelle as cat_libelle FROM products p " +
                "JOIN categories c ON p.category_id = c.id";

        try (Connection conn = ConnexionDB.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Categorie cat = new Categorie(rs.getInt("category_id"), rs.getString("cat_libelle"));
                produits.add(new Produit(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    cat,
                    rs.getDouble("prix_vente"),
                    rs.getInt("stock_actuel"),
                    rs.getInt("seuil_alerte")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produits;
    }

    public void ajouter(Produit produit) throws SQLException {
        String sql = "INSERT INTO products (nom, category_id, prix_vente, stock_actuel, seuil_alerte) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setInt(2, produit.getCategorie().getId());
            ps.setDouble(3, produit.getPrixVente());
            ps.setInt(4, produit.getStockActuel());
            ps.setInt(5, produit.getSeuilAlerte());
            ps.executeUpdate();
        }
    }

    public void modifier(Produit produit) throws SQLException {
        String sql = "UPDATE products SET nom=?, category_id=?, prix_vente=?, seuil_alerte=? WHERE id=?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setInt(2, produit.getCategorie().getId());
            ps.setDouble(3, produit.getPrixVente());
            ps.setInt(4, produit.getSeuilAlerte()); // On ne modifie pas le stock ici, seulement via MouvementStock
            ps.setInt(5, produit.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void memeAJourStock(int produitId, int nouveauStock) throws SQLException {
        String sql = "UPDATE products SET stock_actuel = ? WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nouveauStock);
            ps.setInt(2, produitId);
            ps.executeUpdate();
        }
    }
}
