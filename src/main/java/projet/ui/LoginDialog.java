package projet.ui;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import projet.entities.Utilisateur;
import projet.services.UtilisateurController;

public class LoginDialog extends JDialog {
    
    private JTextField txtLogin;
    private JPasswordField txtPass;
    private boolean succeeded;
    private Utilisateur authenticatedUser;
    private UtilisateurController utilisateurController;
    private int failedAttempts = 0;
    private boolean setupMode = false;

    public LoginDialog(Frame parent) {
        super(parent, "Connexion", true);
        this.utilisateurController = new UtilisateurController();
        this.setupMode = detectSetupMode();
        if (setupMode) {
            setTitle("Initialisation - Créer l'administrateur");
        }

        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BACKGROUND);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        GridBagConstraints cs = new GridBagConstraints();

        cs.fill = GridBagConstraints.HORIZONTAL;
        cs.insets = new Insets(5, 5, 5, 5); // Add some padding

        // Titre + sous-titre
        cs.gridx = 0;
        cs.gridy = 0;
        cs.gridwidth = 3;
        JLabel lblTitle = new JLabel(setupMode ? "Configuration initiale" : "Connexion à RESTO IAI");
        lblTitle.setFont(Theme.FONT_TITLE.deriveFont(20f));
        card.add(lblTitle, cs);

        cs.gridy = 1;
        JLabel lblSub = new JLabel(setupMode
                ? "Créez le premier compte administrateur."
                : "Entrez vos identifiants pour accéder au tableau de bord.");
        lblSub.setFont(Theme.FONT_SMALL);
        lblSub.setForeground(Theme.TEXT_SECONDARY);
        card.add(lblSub, cs);

        JLabel lbLogin = new JLabel("Login: ");
        lbLogin.setFont(Theme.FONT_REGULAR);
        cs.gridx = 0;
        cs.gridy = 2;
        cs.gridwidth = 1;
        card.add(lbLogin, cs);

        txtLogin = new JTextField(20);
        txtLogin.setFont(Theme.FONT_REGULAR);
        cs.gridx = 1;
        cs.gridy = 2;
        cs.gridwidth = 2;
        card.add(txtLogin, cs);

        JLabel lbPass = new JLabel("Mot de passe: ");
        lbPass.setFont(Theme.FONT_REGULAR);
        cs.gridx = 0;
        cs.gridy = 3;
        cs.gridwidth = 1;
        card.add(lbPass, cs);

        txtPass = new JPasswordField(20);
        txtPass.setFont(Theme.FONT_REGULAR);
        cs.gridx = 1;
        cs.gridy = 3;
        cs.gridwidth = 2;
        card.add(txtPass, cs);

        // Espacement
        cs.gridy = 4;
        card.add(Box.createVerticalStrut(10), cs);

        StyledButton btnLogin = new StyledButton(setupMode ? "Créer l'administrateur" : "Se connecter", Theme.PRIMARY);
        btnLogin.addActionListener(e -> {
            handlePrimaryAction(btnLogin);
        });

        StyledButton btnCancel = new StyledButton("Annuler", Theme.DANGER);
        btnCancel.addActionListener(e -> dispose());

        cs.gridx = 1;
        cs.gridy = 5;
        cs.gridwidth = 1;
        card.add(btnLogin, cs);

        cs.gridx = 2;
        card.add(btnCancel, cs);

        wrapper.add(card, new GridBagConstraints());
        getContentPane().add(wrapper, BorderLayout.CENTER);

        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    public String getUsername() {
        return txtLogin.getText();
    }

    public boolean isAuthentifie() {
        return succeeded;
    }

    public Utilisateur getAuthenticatedUser() {
        return authenticatedUser;
    }

    private boolean detectSetupMode() {
        try {
            return !utilisateurController.hasAnyUser();
        } catch (SQLException e) {
            // Si la table n'existe pas encore / DB indisponible, on ne force pas le setup.
            return false;
        }
    }

    private void handlePrimaryAction(StyledButton btnLogin) {
        String login = getUsername();
        char[] pass = txtPass.getPassword();
        try {
            if (setupMode) {
                utilisateurController.ajouter(login, pass, "ADMIN");
                authenticatedUser = utilisateurController.findByLogin(login);
                succeeded = true;
                dispose();
                return;
            }

            Utilisateur u = utilisateurController.chkLogin(login, pass);
            if (u != null) {
                authenticatedUser = u;
                succeeded = true;
                dispose();
            } else {
                failedAttempts++;
                JOptionPane.showMessageDialog(LoginDialog.this,
                        "Identifiants invalides",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                txtPass.setText("");
                succeeded = false;

                if (failedAttempts >= 5) {
                    btnLogin.setEnabled(false);
                    JOptionPane.showMessageDialog(LoginDialog.this,
                            "Trop de tentatives. Réessayez dans quelques instants.",
                            "Sécurité",
                            JOptionPane.WARNING_MESSAGE);
                    // Réactivation simple (côté client) après ~15s
                    new javax.swing.Timer(15_000, evt -> {
                        failedAttempts = 0;
                        btnLogin.setEnabled(true);
                        ((javax.swing.Timer) evt.getSource()).stop();
                    }).start();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(LoginDialog.this,
                    "Erreur d'accès aux données : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            succeeded = false;
        } finally {
            Arrays.fill(pass, '\0');
        }
    }
}
