package projet.services;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import projet.dao.MouvementStockDAO;
import projet.dao.ProduitDAO;
import projet.entities.MouvementStock;
import projet.entities.Produit;
import projet.entities.TypeMouvement;

public class StockController {
    
    private MouvementStockDAO mouvementDAO;
    private ProduitDAO produitDAO; // Pour vérifications si besoin

    public StockController() {
        this.mouvementDAO = new MouvementStockDAO();
        this.produitDAO = new ProduitDAO();
    }

    public void entreeStock(Produit p, int quantite, String motif) throws SQLException {
        if (quantite <= 0)
            throw new IllegalArgumentException("Quantité doit être > 0");

        MouvementStock mv = new MouvementStock(0, p, TypeMouvement.ENTREE, quantite, new Date(), motif);
        mouvementDAO.enregistrerMouvement(mv);
    }

    public void sortieStock(Produit p, int quantite, String motif) throws SQLException {
        if (quantite <= 0)
            throw new IllegalArgumentException("Quantité doit être > 0");

        // Vérifier disp
        // Note à moi : L'objet p passé peut avoir un stock obsolète si la vue n'est pas rafraichie.
        // Idéalement on recharge le produit depuis la BD ou on gère ça au niveau DAO/Transaction.
        // Ici on fait confiance à l'appelant ou au DAO qui pourrait checker (check constraint SQL).

        MouvementStock mv = new MouvementStock(0, p, TypeMouvement.SORTIE, quantite, new Date(), motif);
        mouvementDAO.enregistrerMouvement(mv);
    }

    public List<MouvementStock> listerHistorique() {
        try {
            return mouvementDAO.listerHistorique();
        } catch (SQLException e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }
}
