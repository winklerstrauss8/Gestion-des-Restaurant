package projet.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Commande {
    
    private int id;
    private Date dateCommande;
    private EtatCommande etat; // EN_COURS, VALIDÉE, ANNULÉE
    private double total;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() {
    }

    public Commande(int id, Date dateCommande, EtatCommande etat, double total) {
        this.id = id;
        this.dateCommande = dateCommande;
        this.etat = etat;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(Date dateCommande) {
        this.dateCommande = dateCommande;
    }

    public EtatCommande getEtat() {
        return etat;
    }

    public void setEtat(EtatCommande etat) {
        this.etat = etat;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommande> lignes) {
        this.lignes = lignes;
    }

    public void ajouterLigne(LigneCommande ligne) {
        this.lignes.add(ligne);
        this.total += ligne.getMontantLigne();
    }
}
