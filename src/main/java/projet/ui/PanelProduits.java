package projet.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import projet.entities.Categorie;
import projet.entities.Produit;
import projet.services.ProduitController;

public class PanelProduits extends DashboardPanel {
    
    private JTable table;
    private DefaultTableModel model;
    private ProduitController controller; // Using Controller
    private JComboBox<Categorie> comboCategories;
    private JTextField txtNom;
    private JTextField txtPrix;
    private JTextField txtSeuil;
    private int selectedId = -1; // Added for selection

    public PanelProduits() {
        super("Produits", "Gérez la carte et les articles disponibles à la vente.");
        this.controller = new ProduitController();

        JPanel root = getContentPanel();
        root.setLayout(new BorderLayout(10, 10));

        // Formulaire haut
        JPanel formPanel = new JPanel(new FlowLayout());
        formPanel.setBackground(Theme.PANEL_BG);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Gestion Produits",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));

        formPanel.add(createLabel("Nom:"));
        txtNom = new JTextField(10);
        txtNom.setFont(Theme.FONT_SMALL);
        formPanel.add(txtNom);

        formPanel.add(createLabel("Catégorie:"));
        comboCategories = new JComboBox<>();
        comboCategories.setFont(Theme.FONT_SMALL);
        chargerCategories(); // Remplir la combo
        formPanel.add(comboCategories);

        formPanel.add(createLabel("Prix:"));
        txtPrix = new JTextField(5);
        txtPrix.setFont(Theme.FONT_SMALL);
        formPanel.add(txtPrix);

        formPanel.add(createLabel("Seuil Alerte:"));
        txtSeuil = new JTextField(3);
        txtSeuil.setFont(Theme.FONT_SMALL);
        formPanel.add(txtSeuil);

        StyledButton btnAjouter = new StyledButton("Ajouter", Theme.SUCCESS);
        btnAjouter.setFont(Theme.FONT_SMALL);
        btnAjouter.setMargin(new Insets(5, 5, 5, 5)); // Marge réduite
        btnAjouter.addActionListener(e -> ajouterProduit());

        StyledButton btnModifier = new StyledButton("Modifier", Theme.WARNING);
        btnModifier.setFont(Theme.FONT_SMALL);
        btnModifier.setMargin(new Insets(5, 5, 5, 5));
        btnModifier.addActionListener(e -> modifierProduit());

        StyledButton btnSupprimer = new StyledButton("Supprimer", Theme.DANGER);
        btnSupprimer.setFont(Theme.FONT_SMALL);
        btnSupprimer.setMargin(new Insets(5, 5, 5, 5));
        btnSupprimer.addActionListener(e -> supprimerProduit());

        StyledButton btnRefresh = new StyledButton("Rafraîchir", Theme.PRIMARY);
        btnRefresh.setFont(Theme.FONT_SMALL);
        btnRefresh.setMargin(new Insets(5, 5, 5, 5));
        btnRefresh.addActionListener(e -> chargerProduits());

        formPanel.add(btnAjouter);
        formPanel.add(btnModifier);
        formPanel.add(btnSupprimer);
        formPanel.add(btnRefresh);

        root.add(formPanel, BorderLayout.NORTH);

        // Table Centre
        String[] colonnes = { "ID", "Nom", "Catégorie", "Prix", "Stock", "Alerte" };
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(Theme.FONT_REGULAR);
        table.getTableHeader().setFont(Theme.FONT_BOLD);

        table.getSelectionModel().addListSelectionListener(e -> selectionnerProduit());
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        chargerProduits();
    }

    // ... Methods below will use controller ...

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL);
        return label;
    }

    private void chargerCategories() {
        comboCategories.removeAllItems();
        List<Categorie> cats = controller.listerCategories();
        for (Categorie c : cats) {
            comboCategories.addItem(c);
        }
    }

    private void chargerProduits() {
        model.setRowCount(0); // Clear
        List<Produit> produits = controller.listerProduits();
        for (Produit p : produits) {
            model.addRow(new Object[] {
                    p.getId(),
                    p.getNom(),
                    p.getCategorie().getLibelle(),
                    p.getPrixVente(),
                    p.getStockActuel(),
                    p.getSeuilAlerte()
            });
        }
    }

    private void selectionnerProduit() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedId = (int) model.getValueAt(row, 0);
            txtNom.setText((String) model.getValueAt(row, 1));
            // Pour la catégorie
            String catLibelle = (String) model.getValueAt(row, 2);
            for (int i = 0; i < comboCategories.getItemCount(); i++) {
                if (comboCategories.getItemAt(i).getLibelle().equals(catLibelle)) {
                    comboCategories.setSelectedIndex(i);
                    break;
                }
            }
            txtPrix.setText(model.getValueAt(row, 3).toString());
            txtSeuil.setText(model.getValueAt(row, 5).toString());
        } else {
            selectedId = -1;
        }
    }

    private void ajouterProduit() {
        try {
            String nom = txtNom.getText();
            Categorie cat = (Categorie) comboCategories.getSelectedItem();
            double prix = Double.parseDouble(txtPrix.getText());
            int seuil = Integer.parseInt(txtSeuil.getText());

            controller.ajouterProduit(nom, cat, prix, seuil);

            chargerProduits();
            JOptionPane.showMessageDialog(this, "Produit ajouté !");

            // Clear fields
            txtNom.setText("");
            txtPrix.setText("");
            txtSeuil.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Erreur format. Vérifiez prix et seuil.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void modifierProduit() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à modifier", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nom = txtNom.getText();
            Categorie cat = (Categorie) comboCategories.getSelectedItem();
            double prix = Double.parseDouble(txtPrix.getText());
            int seuil = Integer.parseInt(txtSeuil.getText());

            controller.modifierProduit(selectedId, nom, cat, prix, seuil);

            chargerProduits();
            JOptionPane.showMessageDialog(this, "Produit modifié !");

            // Clear fields
            txtNom.setText("");
            txtPrix.setText("");
            txtSeuil.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void supprimerProduit() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à supprimer", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Supprimer ?", "Confirmer",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                controller.supprimerProduit(selectedId);
                chargerProduits();
                // Clear fields
                txtNom.setText("");
                txtPrix.setText("");
                txtSeuil.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
            }
        }
    }
}
