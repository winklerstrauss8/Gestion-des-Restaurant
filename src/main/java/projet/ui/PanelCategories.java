package projet.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import projet.entities.Categorie;
import projet.services.CategorieController;

public class PanelCategories extends DashboardPanel {
    private CategorieController controller;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtLibelle;
    private int selectedId = -1;

    public PanelCategories() {
        super("Catégories", "Organisez les catégories de produits du restaurant.");
        this.controller = new CategorieController();

        JPanel root = getContentPanel();
        root.setLayout(new BorderLayout(10, 10));

        // --- Formulaire ---
        JPanel formPanel = new JPanel(new FlowLayout());
        formPanel.setBackground(Theme.PANEL_BG);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Gestion Catégories",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));

        formPanel.add(new JLabel("Libellé:"));
        txtLibelle = new JTextField(20);
        formPanel.add(txtLibelle);

        StyledButton btnAjouter = new StyledButton("Ajouter", Theme.SUCCESS);
        btnAjouter.addActionListener(e -> ajouter());

        StyledButton btnModifier = new StyledButton("Modifier", Theme.WARNING);
        btnModifier.addActionListener(e -> modifier());

        StyledButton btnSupprimer = new StyledButton("Supprimer", Theme.DANGER);
        btnSupprimer.addActionListener(e -> supprimer());

        StyledButton btnRefresh = new StyledButton("Rafraîchir", Theme.PRIMARY);
        btnRefresh.addActionListener(e -> chargerDonnees());

        formPanel.add(btnAjouter);
        formPanel.add(btnModifier);
        formPanel.add(btnSupprimer);
        formPanel.add(btnRefresh);

        root.add(formPanel, BorderLayout.NORTH);

        // --- Table ---
        String[] cols = { "ID", "Libellé" };
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(Theme.FONT_REGULAR);
        table.getTableHeader().setFont(Theme.FONT_BOLD);

        table.getSelectionModel().addListSelectionListener(e -> selectionner());
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        chargerDonnees();
    }

    private void chargerDonnees() {
        model.setRowCount(0);
        List<Categorie> list = controller.listerCategories();
        for (Categorie c : list) {
            model.addRow(new Object[] { c.getId(), c.getLibelle() });
        }
    }

    private void selectionner() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedId = (int) model.getValueAt(row, 0);
            txtLibelle.setText((String) model.getValueAt(row, 1));
        } else {
            selectedId = -1;
        }
    }

    private void ajouter() {
        try {
            controller.ajouterCategorie(txtLibelle.getText());
            chargerDonnees();
            txtLibelle.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifier() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une catégorie à modifier", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            controller.modifierCategorie(selectedId, txtLibelle.getText());
            chargerDonnees();
            txtLibelle.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une catégorie à supprimer", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int opt = JOptionPane.showConfirmDialog(this, "Supprimer cette catégorie ?", "Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            try {
                controller.supprimerCategorie(selectedId);
                chargerDonnees();
                txtLibelle.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur (Impossible si utilisée): " + ex.getMessage(), "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
