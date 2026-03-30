package projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import projet.utils.ConnexionDB;

public class StatistiqueDAO {
    
    // Retourne le top N des produits les plus vendus (en quantité)
    public Map<String, Integer> getTopProduits(int limit) throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT p.nom, SUM(l.quantite) as total_qte " +
                "FROM order_lines l " +
                "JOIN products p ON l.product_id = p.id " +
                "GROUP BY p.nom " +
                "ORDER BY total_qte DESC " +
                "LIMIT ?";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.put(rs.getString("nom"), rs.getInt("total_qte"));
                }
            }
        }
        return stats;
    }

    // Retourne le CA par jour (ex: "2023-10-25" -> 15000.0)
    public Map<String, Double> getChiffreAffairesParJour() throws SQLException {
        Map<String, Double> stats = new HashMap<>();
        // On ne prend que les commandes validées pour le CA réel
        String sql = "SELECT DATE(date_commande) as jour, SUM(total) as ca " +
                "FROM orders " +
                "WHERE etat = 'VALIDÉE' " +
                "GROUP BY DATE(date_commande) " +
                "ORDER BY jour DESC LIMIT 30"; // 30 derniers jours avec ventes

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                stats.put(rs.getString("jour"), rs.getDouble("ca"));
            }
        }
        return stats;
    }

    // Retourne le CA total sur une période
    public double getChiffreAffairesPeriode(Date debut, Date fin) throws SQLException {
        double ca = 0;
        String sql = "SELECT SUM(total) as ca FROM orders " +
                "WHERE etat = 'VALIDÉE' AND date_commande BETWEEN ? AND ?";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, new java.sql.Timestamp(debut.getTime()));
            ps.setTimestamp(2, new java.sql.Timestamp(fin.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ca = rs.getDouble("ca");
                }
            }
        }
        return ca;
    }

    // Détails des ventes par produit sur une période
    public java.util.List<Map<String, Object>> getDetailsVentesPeriode(Date debut, Date fin) throws SQLException {
        java.util.List<Map<String, Object>> details = new java.util.ArrayList<>();
        String sql = "SELECT p.nom, SUM(l.quantite) as qte, SUM(l.prix_unitaire * l.quantite) as total " +
                "FROM order_lines l " +
                "JOIN products p ON l.product_id = p.id " +
                "JOIN orders o ON l.order_id = o.id " +
                "WHERE o.etat = 'VALIDÉE' AND o.date_commande BETWEEN ? AND ? " +
                "GROUP BY p.nom " +
                "ORDER BY total DESC";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, new java.sql.Timestamp(debut.getTime()));
            ps.setTimestamp(2, new java.sql.Timestamp(fin.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("produit", rs.getString("nom"));
                    row.put("quantite", rs.getInt("qte"));
                    row.put("total", rs.getDouble("total"));
                    details.add(row);
                }
            }
        }
        return details;
    }
}
