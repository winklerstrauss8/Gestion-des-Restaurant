package projet.entities;

public class LigneCommande {
    
    private int id;
    private int commandeId;
    private Produit produit;
    private int quantite;
    private double prixUnitaire;
    private double montantLigne;

    public LigneCommande() {
    }

    public LigneCommande(int id, int commandeId, Produit produit, int quantite, double prixUnitaire) {
        this.id = id;
        this.commandeId = commandeId;
        this.produit = produit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantLigne = quantite * prixUnitaire;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(int commandeId) {
        this.commandeId = commandeId;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
        this.montantLigne = this.quantite * this.prixUnitaire;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
        this.montantLigne = this.quantite * this.prixUnitaire;
    }

    public double getMontantLigne() {
        return montantLigne;
    }

    public void setMontantLigne(double montantLigne) {
        this.montantLigne = montantLigne;
    }
}
