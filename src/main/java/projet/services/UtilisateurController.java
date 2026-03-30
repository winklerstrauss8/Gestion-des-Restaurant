package projet.services;

import java.sql.SQLException;
import java.util.List;
import java.util.Arrays;

import projet.dao.UtilisateurDAO;
import projet.entities.Utilisateur;

public class UtilisateurController {
    
    private UtilisateurDAO utilisateurDAO;

    public UtilisateurController() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    public List<Utilisateur> listerTout() {
        return utilisateurDAO.listerTout();
    }

    public Utilisateur chkLogin(String login, char[] password) throws SQLException {
        if (login == null || login.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.length == 0) {
            return null;
        }
        return utilisateurDAO.chkLogin(login, password);
    }

    public boolean hasAnyUser() throws SQLException {
        return utilisateurDAO.hasAnyUser();
    }

    public Utilisateur findByLogin(String login) throws SQLException {
        if (login == null || login.trim().isEmpty()) {
            return null;
        }
        return utilisateurDAO.findByLogin(login);
    }

    public void ajouter(String login, char[] password, String role) throws SQLException {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Le login ne peut pas être vide.");
        }
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide.");
        }
        try {
            Utilisateur u = new Utilisateur(0, login, new String(password), role);
            utilisateurDAO.ajouter(u);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public void modifier(int id, String login, char[] password, String role) throws SQLException {
        if (id <= 0)
            throw new IllegalArgumentException("ID invalide");
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Le login ne peut pas être vide.");
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Le rôle ne peut pas être vide.");
        }
        boolean updatePassword = password != null && password.length > 0;
        try {
            Utilisateur u = new Utilisateur(id, login, updatePassword ? new String(password) : null, role);
            utilisateurDAO.modifier(u, updatePassword);
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    public void supprimer(int id) throws SQLException {
        if (id <= 0)
            throw new IllegalArgumentException("ID invalide");
        utilisateurDAO.supprimer(id);
    }
}
