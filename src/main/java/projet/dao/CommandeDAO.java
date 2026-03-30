package projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import projet.entities.Commande;
import projet.entities.EtatCommande;
import projet.entities.LigneCommande;
import projet.entities.Produit;
import projet.utils.ConnexionDB;
import java.sql.Timestamp;

public class CommandeDAO {
    
    public void enregistrerCommande(Commande commande) throws SQLException {
        try (Connection conn = ConnexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Créer la commande
                String sqlCmd = "INSERT INTO orders (date_commande, etat, total) VALUES (?, ?, ?)";
                int commandeId;
                try (PreparedStatement psCommande = conn.prepareStatement(sqlCmd, Statement.RETURN_GENERATED_KEYS)) {
                    psCommande.setTimestamp(1, new Timestamp(commande.getDateCommande().getTime()));
                    psCommande.setString(2, commande.getEtat().name());
                    psCommande.setDouble(3, commande.getTotal());
                    psCommande.executeUpdate();

                    try (ResultSet rsKeys = psCommande.getGeneratedKeys()) {
                        if (!rsKeys.next()) {
                            throw new SQLException("Impossible de récupérer l'identifiant de la commande.");
                        }
                        commandeId = rsKeys.getInt(1);
                    }
                }

                // 2. Insérer les lignes et décrémenter le stock (avec garde anti-stock négatif)
                String sqlLigne = "INSERT INTO order_lines (order_id, product_id, quantite, prix_unitaire, montant_ligne) VALUES (?, ?, ?, ?, ?)";
                String sqlStock = "UPDATE products SET stock_actuel = stock_actuel - ? WHERE id = ? AND stock_actuel >= ?";

                try (PreparedStatement psLigne = conn.prepareStatement(sqlLigne);
                        PreparedStatement psStock = conn.prepareStatement(sqlStock)) {

                    for (LigneCommande ligne : commande.getLignes()) {
                        int qte = ligne.getQuantite();
                        int produitId = ligne.getProduit().getId();
                        if (qte <= 0) {
                            throw new SQLException("Quantité invalide pour le produit " + produitId);
                        }

                        if (commande.getEtat() == EtatCommande.VALIDÉE) {
                            psStock.setInt(1, qte);
                            psStock.setInt(2, produitId);
                            psStock.setInt(3, qte);
                            int updated = psStock.executeUpdate();
                            if (updated != 1) {
                                throw new SQLException("Stock insuffisant pour le produit " + produitId);
                            }
                        }

                        psLigne.setInt(1, commandeId);
                        psLigne.setInt(2, produitId);
                        psLigne.setInt(3, qte);
                        psLigne.setDouble(4, ligne.getPrixUnitaire());
                        psLigne.setDouble(5, ligne.getMontantLigne());
                        psLigne.addBatch();
                    }

                    psLigne.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<Commande> listerTout() throws SQLException {

        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY date_commande DESC";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Commande c = new Commande();
                c.setId(rs.getInt("id"));
                c.setDateCommande(rs.getTimestamp("date_commande"));
                c.setTotal(rs.getDouble("total"));
                // Conversion String -> Enum
                try {
                    c.setEtat(EtatCommande.valueOf(rs.getString("etat")));
                } catch (Exception e) {
                    c.setEtat(EtatCommande.EN_COURS);
                }
                commandes.add(c);
            }
        }
        return commandes;
    }

    public List<LigneCommande> chargerLignes(int commandeId) throws SQLException {
        
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT l.*, p.nom, p.prix_vente FROM order_lines l " +
                "JOIN products p ON l.product_id = p.id " +
                "WHERE l.order_id = ?";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commandeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produit p = new Produit();
                    p.setId(rs.getInt("product_id"));
                    p.setNom(rs.getString("nom"));
                    p.setPrixVente(rs.getDouble("prix_vente"));

                    LigneCommande ligne = new LigneCommande();
                    ligne.setId(rs.getInt("id"));
                    ligne.setProduit(p);
                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                    ligne.setMontantLigne(rs.getDouble("montant_ligne"));

                    lignes.add(ligne);
                }
            }
        }
         
        return lignes;
    }

    //Mises à jour apporter par Ced
    //ANNULER UNE COMMANDE
    public void annulerCommande(int commandeId) throws SQLException {
        try (Connection conn = ConnexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                EtatCommande etatActuel = null;
                String sqlEtat = "SELECT etat FROM orders WHERE id = ?";
                try (PreparedStatement psEtat = conn.prepareStatement(sqlEtat)) {
                    psEtat.setInt(1, commandeId);
                    try (ResultSet rs = psEtat.executeQuery()) {
                        if (rs.next()) {
                            try {
                                etatActuel = EtatCommande.valueOf(rs.getString("etat"));
                            } catch (Exception ignored) {
                                etatActuel = null;
                            }
                        }
                    }
                }

                // Restaurer le stock uniquement si la commande était VALIDÉE (sinon double-crédit possible)
                if (etatActuel == EtatCommande.VALIDÉE) {
                    String sqlGetLines = "SELECT product_id, quantite FROM order_lines WHERE order_id = ?";
                    String sqlStock = "UPDATE products SET stock_actuel = stock_actuel + ? WHERE id = ?";
                    try (PreparedStatement psGetLines = conn.prepareStatement(sqlGetLines);
                            PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                        psGetLines.setInt(1, commandeId);
                        try (ResultSet rsLines = psGetLines.executeQuery()) {
                            while (rsLines.next()) {
                                int prodId = rsLines.getInt("product_id");
                                int qte = rsLines.getInt("quantite");
                                psStock.setInt(1, qte);
                                psStock.setInt(2, prodId);
                                psStock.addBatch();
                            }
                        }
                        psStock.executeBatch();
                    }
                }

                String sqlStatus = "UPDATE orders SET etat = ? WHERE id = ?";
                try (PreparedStatement psStatus = conn.prepareStatement(sqlStatus)) {
                    psStatus.setString(1, EtatCommande.ANNULÉE.name());
                    psStatus.setInt(2, commandeId);
                    psStatus.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

}
    
