package projet.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import projet.entities.Utilisateur;
import projet.services.UtilisateurController;

public class PanelUtilisateurs extends DashboardPanel {
    
    private JTable table;
    private DefaultTableModel model;
    private UtilisateurController controller;
    private JTextField txtLogin;
    private JPasswordField txtPass;
    private JComboBox<String> comboRole;
    private int selectedId = -1;

    public PanelUtilisateurs() {
        super("Utilisateurs", "Gérez les comptes et les rôles d’accès à l’application.");
        this.controller = new UtilisateurController();

        JPanel root = getContentPanel();
        root.setLayout(new BorderLayout(10, 10));

        // --- Formulaire (Haut) ---
        JPanel formPanel = new JPanel(new FlowLayout());
        formPanel.setBackground(Theme.PANEL_BG);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Gestion Utilisateur",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));

        formPanel.add(new JLabel("Login:"));
        txtLogin = new JTextField(12);
        formPanel.add(txtLogin);

        formPanel.add(new JLabel("Mot de passe:"));
        txtPass = new JPasswordField(12);
        formPanel.add(txtPass);

        formPanel.add(new JLabel("Rôle:"));
        comboRole = new JComboBox<>(new String[] { "USER", "ADMIN" });
        formPanel.add(comboRole);

        StyledButton btnAjouter = new StyledButton("Ajouter", Theme.SUCCESS);
        StyledButton btnModifier = new StyledButton("Modifier", Theme.WARNING);
        StyledButton btnSupprimer = new StyledButton("Supprimer", Theme.DANGER);
        StyledButton btnVider = new StyledButton("Effacer", Theme.PRIMARY);

        formPanel.add(btnAjouter);
        formPanel.add(btnModifier);
        formPanel.add(btnSupprimer);
        formPanel.add(btnVider);

        root.add(formPanel, BorderLayout.NORTH);

        // --- Table (Centre) ---
        String[] colonnes = { "ID", "Login", "Rôle" };
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table non éditable directement
            }
        };
        table = new JTable(model);
        table.setFont(Theme.FONT_REGULAR);
        table.setRowHeight(24);
        table.getTableHeader().setFont(Theme.FONT_BOLD);
        table.getSelectionModel().addListSelectionListener(e -> selectionnerUtilisateur());
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Actions ---
        btnAjouter.addActionListener(e -> ajouterUtilisateur());
        btnModifier.addActionListener(e -> modifierUtilisateur());
        btnSupprimer.addActionListener(e -> supprimerUtilisateur());
        btnVider.addActionListener(e -> viderFormulaire());

        chargerUtilisateurs();
    }

    private void chargerUtilisateurs() {
        model.setRowCount(0);
        List<Utilisateur> users = controller.listerTout();
        for (Utilisateur u : users) {
            model.addRow(new Object[] { u.getId(), u.getLogin(), u.getRole() });
        }
    }

    private void selectionnerUtilisateur() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedId = (int) model.getValueAt(row, 0);
            txtLogin.setText((String) model.getValueAt(row, 1));
            txtPass.setText("");
            comboRole.setSelectedItem(model.getValueAt(row, 2));
        }
    }

    private void viderFormulaire() {
        txtLogin.setText("");
        txtPass.setText("");
        comboRole.setSelectedIndex(0);
        selectedId = -1;
        table.clearSelection();
    }

    private void ajouterUtilisateur() {
        char[] pass = null;
        try {
            String login = txtLogin.getText();
            pass = txtPass.getPassword();
            String role = (String) comboRole.getSelectedItem();

            controller.ajouter(login, pass, role);
            chargerUtilisateurs();
            viderFormulaire();
            JOptionPane.showMessageDialog(this, "Utilisateur ajouté.");

        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        } finally {
            if (pass != null) {
                Arrays.fill(pass, '\0');
            }
        }
    }

    private void modifierUtilisateur() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur à modifier.");
            return;
        }
        char[] pass = null;
        try {
            String login = txtLogin.getText();
            pass = txtPass.getPassword();
            String role = (String) comboRole.getSelectedItem();

            controller.modifier(selectedId, login, pass, role);
            chargerUtilisateurs();
            viderFormulaire();
            JOptionPane.showMessageDialog(this, "Utilisateur modifié.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        } finally {
            if (pass != null) {
                Arrays.fill(pass, '\0');
            }
        }
    }

    private void supprimerUtilisateur() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer cet utilisateur ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.supprimer(selectedId);
                chargerUtilisateurs();
                viderFormulaire();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }
}
