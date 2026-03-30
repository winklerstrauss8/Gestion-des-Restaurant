package projet.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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

import projet.entities.MouvementStock;
import projet.entities.Produit;
import projet.services.ProduitController;
import projet.services.StockController;

public class PanelStock extends DashboardPanel {
    
    private StockController stockController;
    private ProduitController produitController;

    private JComboBox<Produit> comboProduits;
    private JTextField txtQuantite;
    private JTextField txtMotif;
    private JTable table;
    private DefaultTableModel model;

    public PanelStock() {
        super("Stock", "Enregistrez les entrées et sorties de stock.");
        this.stockController = new StockController();
        this.produitController = new ProduitController();

        JPanel root = getContentPanel();
        root.setLayout(new BorderLayout(10, 10));

        // --- Formulaire (GridBagLayout pour meilleur contrôle) ---
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Theme.PANEL_BG);
        panelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Mouvement de Stock",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Ligne 1 : Produit
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelForm.add(new JLabel("Produit :"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        comboProduits = new JComboBox<>();
        comboProduits.setFont(Theme.FONT_REGULAR);
        panelForm.add(comboProduits, gbc);

        // Ligne 1 (Suite) : Quantité (Côte à côte)
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        panelForm.add(new JLabel("Quantité :"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        txtQuantite = new JTextField(10);
        txtQuantite.setFont(Theme.FONT_REGULAR);
        panelForm.add(txtQuantite, gbc);

        // Ligne 2 : Motif
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panelForm.add(new JLabel("Motif :"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 3; // Prend tout le reste de la largeur
        txtMotif = new JTextField();
        txtMotif.setFont(Theme.FONT_REGULAR);
        panelForm.add(txtMotif, gbc);

        StyledButton btnEntree = new StyledButton("ENTRÉE (+)", Theme.SUCCESS);
        btnEntree.addActionListener(e -> enregistrerMouvement("ENTRÉE"));

        StyledButton btnSortie = new StyledButton("SORTIE (-)", Theme.DANGER);
        btnSortie.addActionListener(e -> enregistrerMouvement("SORTIE"));

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setBackground(Theme.BACKGROUND);
        btnPanel.add(btnEntree);
        btnPanel.add(btnSortie);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(panelForm, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);

        root.add(topContainer, BorderLayout.NORTH);

        // --- Historique ---
        String[] columns = { "ID", "Produit", "Type", "Quantité", "Date", "Motif" };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(35); // Augmenter hauteur ligne
        table.setFont(Theme.FONT_REGULAR); // Police plus grande
        table.getTableHeader().setFont(Theme.FONT_BOLD);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel lblHist = new JLabel("Historique des mouvements");
        lblHist.setFont(Theme.FONT_BOLD);
        bottomPanel.add(lblHist, BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        root.add(bottomPanel, BorderLayout.SOUTH);
        bottomPanel.setPreferredSize(new Dimension(800, 400)); // Plus de place pour la table

        chargerProduits();
        chargerHistorique();
    }

    private void chargerProduits() {
        comboProduits.removeAllItems();
        List<Produit> produits = produitController.listerProduits();
        for (Produit p : produits) {
            comboProduits.addItem(p);
        }
    }

    private void chargerHistorique() {
        model.setRowCount(0);
        try {
            List<MouvementStock> mouvements = stockController.listerHistorique();
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");

            for (MouvementStock m : mouvements) {
                model.addRow(new Object[] {
                        m.getId(),
                        m.getProduit().getNom(),
                        m.getType(),
                        m.getQuantite(),
                        sdf.format(m.getDateMouvement()),
                        m.getMotif()
                });
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log error
            // On évite un popup bloquant au chargement, mais on pourrait le mettre
        }
    }

    private void enregistrerMouvement(String type) {
        try {
            Produit p = (Produit) comboProduits.getSelectedItem();
            int qte = Integer.parseInt(txtQuantite.getText());
            String motif = txtMotif.getText();

            if (p == null)
                return;

            if (type.equals("ENTRÉE")) {
                stockController.entreeStock(p, qte, motif);
            } else {
                stockController.sortieStock(p, qte, motif);
            }

            JOptionPane.showMessageDialog(this, "Mouvement enregistré !");
            txtQuantite.setText("");
            txtMotif.setText("");
            chargerHistorique(); // TODO: implémenter le refresh

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantité invalide");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        }
    }
}
