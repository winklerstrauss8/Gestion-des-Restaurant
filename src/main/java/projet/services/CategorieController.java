package projet.services;

import java.sql.SQLException;
import java.util.List;

import projet.dao.CategorieDAO;
import projet.entities.Categorie;

public class CategorieController {
    
    private CategorieDAO categorieDAO;

    public CategorieController() {
        this.categorieDAO = new CategorieDAO();
    }

    public List<Categorie> listerCategories() {
        return categorieDAO.listerTout();
    }

    public void ajouterCategorie(String libelle) throws SQLException {
        if (libelle == null || libelle.trim().isEmpty()) {
            throw new IllegalArgumentException("Le libellé ne peut pas être vide");
        }
        Categorie c = new Categorie();
        c.setLibelle(libelle);
        categorieDAO.ajouter(c);
    }

    public void modifierCategorie(int id, String libelle) throws SQLException {
        if (libelle == null || libelle.trim().isEmpty()) {
            throw new IllegalArgumentException("Le libellé ne peut pas être vide");
        }
        Categorie c = new Categorie(id, libelle);
        categorieDAO.modifier(c);
    }

    public void supprimerCategorie(int id) throws SQLException {
        categorieDAO.supprimer(id);
    }
}