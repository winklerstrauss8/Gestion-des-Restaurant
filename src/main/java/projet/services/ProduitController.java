package projet.services;

import java.sql.SQLException;
import java.util.List;

import projet.dao.CategorieDAO;
import projet.dao.ProduitDAO;
import projet.entities.Categorie;
import projet.entities.Produit;

public class ProduitController {
    
    private ProduitDAO produitDAO;
    private CategorieDAO categorieDAO;

    public ProduitController() {
        this.produitDAO = new ProduitDAO();
        this.categorieDAO = new CategorieDAO();
    }

    // --- Catégories ---
    public List<Categorie> listerCategories() {
        return categorieDAO.listerTout();
    }

    // --- Produits ---
    public List<Produit> listerProduits() {
        return produitDAO.listerTout();
    }

    public void ajouterProduit(String nom, Categorie categorie, double prixVente, int seuilAlerte) throws SQLException {
        if (nom == null || nom.trim().isEmpty())
            throw new IllegalArgumentException("Nom produit obligatoire");
        if (prixVente <= 0)
            throw new IllegalArgumentException("Le prix doit être positif");
        if (categorie == null)
            throw new IllegalArgumentException("Catégorie obligatoire");

        // Stock initial à 0 par défaut selon règles métier (doit passer par MouvementStock pour augmenter),
        // ou permettre l'init. Ici on suit la création simple.
        Produit p = new Produit(0, nom, categorie, prixVente, 0, seuilAlerte);
        produitDAO.ajouter(p);
    }

    // Modification (sans toucher au stock)
    public void modifierProduit(int id, String nom, Categorie categorie, double prixVente, int seuilAlerte) throws SQLException {
        Produit p = new Produit(id, nom, categorie, prixVente, 0, seuilAlerte); // Stock 0 car non utilisé en update
        produitDAO.modifier(p);
    }

    public void supprimerProduit(int id) throws SQLException {
        produitDAO.supprimer(id);
    }
}
