package projet.services;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import projet.dao.StatistiqueDAO;

public class StatistiqueController {
    
    private StatistiqueDAO statDAO;

    public StatistiqueController() {
        this.statDAO = new StatistiqueDAO();
    }

    public Map<String, Integer> getTopProduits() {
        try {
            return statDAO.getTopProduits(5); // Top 5 par défaut
        } catch (SQLException e) {
            e.printStackTrace();
            return new java.util.HashMap<>();
        }
    }

    public Map<String, Double> getCaParJour() {
        try {
            return statDAO.getChiffreAffairesParJour();
        } catch (SQLException e) {
            e.printStackTrace();
            return new java.util.HashMap<>();
        }
    }

    public double getCaPeriode(Date d1, Date d2) {
        try {
            return statDAO.getChiffreAffairesPeriode(d1, d2);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public List<Map<String, Object>> getDetailsVentesPeriode(Date d1, Date d2) {
        try {
            return statDAO.getDetailsVentesPeriode(d1, d2);
        } catch (SQLException e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }
}
