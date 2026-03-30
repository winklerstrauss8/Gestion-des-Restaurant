package projet.entities;

import java.util.Date;

public class MouvementStock {
    
    private int id;
    private Produit produit;
    private TypeMouvement type; // ENTRÉE, SORTIE
    private int quantite;
    private Date dateMouvement;
    private String motif;

    public MouvementStock() {
    }

    public MouvementStock(int id, Produit produit, TypeMouvement type, int quantite, Date dateMouvement, String motif) {
        this.id = id;
        this.produit = produit;
        this.type = type;
        this.quantite = quantite;
        this.dateMouvement = dateMouvement;
        this.motif = motif;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public TypeMouvement getType() {
        return type;
    }

    public void setType(TypeMouvement type) {
        this.type = type;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public Date getDateMouvement() {
        return dateMouvement;
    }

    public void setDateMouvement(Date dateMouvement) {
        this.dateMouvement = dateMouvement;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
