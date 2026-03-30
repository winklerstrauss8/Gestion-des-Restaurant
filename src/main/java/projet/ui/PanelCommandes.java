package projet.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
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

import projet.entities.EtatCommande;
import projet.entities.LigneCommande;
import projet.entities.Produit;
import projet.services.CommandeController;
import projet.services.ProduitController;

public class PanelCommandes extends DashboardPanel {
    private CommandeController commandeController;
    private ProduitController produitController;

    private JComboBox<Produit> comboProduits;
    private JTextField txtQuantite;
    private JTable tablePanier;
    private DefaultTableModel modelPanier;
    private JLabel lblTotal;

    private List<LigneCommande> panier; // Panier temporaire en mémoire

    public PanelCommandes() {
        super("Nouvelle commande", "Constituez le panier et validez la commande du client.");
        this.commandeController = new CommandeController();
        this.produitController = new ProduitController();
        this.panier = new ArrayList<>();

        JPanel root = getContentPanel();
        root.setLayout(new BorderLayout(10, 10));

        // --- Bandeau étapes ---
        JPanel stepsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        stepsPanel.setBackground(Theme.BACKGROUND);
        stepsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JLabel step1 = new JLabel("1. Sélection des articles", JLabel.CENTER);
        step1.setFont(Theme.FONT_SMALL);
        step1.setOpaque(true);
        step1.setBackground(Theme.PRIMARY);
        step1.setForeground(java.awt.Color.WHITE);
        step1.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JLabel step2 = new JLabel("2. Vérification du panier", JLabel.CENTER);
        step2.setFont(Theme.FONT_SMALL);
        step2.setOpaque(true);
        step2.setBackground(Theme.PANEL_BG);
        step2.setForeground(Theme.TEXT_SECONDARY);
        step2.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY));

        JLabel step3 = new JLabel("3. Validation / Annulation", JLabel.CENTER);
        step3.setFont(Theme.FONT_SMALL);
        step3.setOpaque(true);
        step3.setBackground(Theme.PANEL_BG);
        step3.setForeground(Theme.TEXT_SECONDARY);
        step3.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY));

        stepsPanel.add(step1);
        stepsPanel.add(step2);
        stepsPanel.add(step3);

        root.add(stepsPanel, BorderLayout.NORTH);

        // --- Haut : Ajout article ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Theme.PANEL_BG);
        topPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Ajouter des articles au panier",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));

        comboProduits = new JComboBox<>();
        comboProduits.setFont(Theme.FONT_REGULAR);
        chargerProduits();

        JLabel lblProd = new JLabel("Produit :");
        lblProd.setFont(Theme.FONT_REGULAR);
        topPanel.add(lblProd);
        topPanel.add(comboProduits);

        JLabel lblQte = new JLabel("Quantité :");
        lblQte.setFont(Theme.FONT_REGULAR);
        topPanel.add(lblQte);

        txtQuantite = new JTextField(5);
        txtQuantite.setText("1");
        txtQuantite.setFont(Theme.FONT_REGULAR);
        topPanel.add(txtQuantite);

        StyledButton btnAjouter = new StyledButton("Ajouter", Theme.PRIMARY);
        btnAjouter.addActionListener(e -> ajouterAuPanier());
        topPanel.add(btnAjouter);

        root.add(topPanel, BorderLayout.NORTH);

            //Mise à jour apporter par Ced
        // --- Centre : Table Panier ---
        String[] cols = { "Produit", "Prix Unitaire", "Quantité", "Sous-Total" };
        modelPanier = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablePanier = new JTable(modelPanier);
        tablePanier.setRowHeight(25);
        tablePanier.setFont(Theme.FONT_REGULAR);
        tablePanier.getTableHeader().setFont(Theme.FONT_BOLD);
        tablePanier.getTableHeader().setBackground(Theme.BACKGROUND);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Theme.BACKGROUND);
        centerPanel.add(new JScrollPane(tablePanier), BorderLayout.CENTER);

        // Boutons Modifier / Supprimer proposition Ced
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Theme.BACKGROUND);

        StyledButton btnModifier = new StyledButton("Modifier quantité", Theme.WARNING);
        btnModifier.addActionListener(e -> modifierLigne());
        actionPanel.add(btnModifier);

        StyledButton btnSupprimer = new StyledButton("Supprimer une Ligne", Theme.DANGER);
        btnSupprimer.addActionListener(e -> supprimerLigne());
        actionPanel.add(btnSupprimer);

        centerPanel.add(actionPanel, BorderLayout.SOUTH);

        root.add(centerPanel, BorderLayout.CENTER);//Fin

        // --- Bas : Validation ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Theme.BACKGROUND);

        lblTotal = new JLabel("Total : 0.00 FCFA");
        lblTotal.setFont(Theme.FONT_TITLE);
        lblTotal.setForeground(Theme.PRIMARY_DARK);
        bottomPanel.add(lblTotal);

        StyledButton btnValider = new StyledButton("VALIDER LA COMMANDE", Theme.SUCCESS);
        btnValider.addActionListener(e -> validerCommande());
        bottomPanel.add(btnValider);

        root.add(bottomPanel, BorderLayout.SOUTH);

        //Mise à jour Ced
        // Bouton Annuler (Tout) en haut ou en bas ?
        // Mettons-le à côté du bouton Valider pour l'instant, ou dans le panel action.
        // Le user a dit "sur l'interface de commande".

        StyledButton btnAnnulerTout = new StyledButton("Annuler la commande", Theme.DANGER);
        btnAnnulerTout.addActionListener(e -> annulerCreationCommande());
        bottomPanel.add(btnAnnulerTout);
    }

    private void annulerCreationCommande() {
        if (panier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le panier est vide.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this,
                "Voulez-vous annuler cette commande ?\nElle sera enregistrée comme ANNULÉE.",
                "Annulation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                // On enregistre avec l'état ANNULÉE
                // Note: CommandeDAO ne décrémente PAS le stock si état != VALIDÉE.
                commandeController.enregistrerCommande(panier, EtatCommande.ANNULÉE);

                JOptionPane.showMessageDialog(this, "Commande annulée et archivée.");
                panier.clear();
                rafraichirTable();

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
            }
        }
    }//Fin

    private void chargerProduits() {
        comboProduits.removeAllItems();
        for (Produit p : produitController.listerProduits()) {
            if (p.getStockActuel() > 0) { // On n'affiche que ce qu'on peut vendre
                comboProduits.addItem(p);
            }
        }
    }

    private void ajouterAuPanier() {
        try {
            Produit p = (Produit) comboProduits.getSelectedItem();
            int qte = Integer.parseInt(txtQuantite.getText());

            if (p == null)
                return;
            if (qte <= 0) {
                JOptionPane.showMessageDialog(this, "Quantité doit être positive");
                return;
            }
            if (qte > p.getStockActuel()) {
                JOptionPane.showMessageDialog(this, "Stock insuffisant ! Disponible : " + p.getStockActuel());
                return;
            }

            // Créer une ligne temporaire (id=0 car pas encore en BD)
            // On utilise p.getPrixVente() comme prix unitaire actuel
            LigneCommande ligne = new LigneCommande(0, 0, p, qte, p.getPrixVente());

            panier.add(ligne);
            rafraichirTable();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Erreur quantité");
        }
    }

    private void rafraichirTable() {
        modelPanier.setRowCount(0);
        double total = 0;
        for (LigneCommande l : panier) {
            modelPanier.addRow(new Object[] {
                    l.getProduit().getNom(),
                    l.getPrixUnitaire(),
                    l.getQuantite(),
                    l.getMontantLigne()
            });
            total += l.getMontantLigne();
        }
        lblTotal.setText("Total : " + String.format("%.2f", total) + " FCFA");
    }

    //Mise à jour
        private void supprimerLigne() {
        int selectedRow = tablePanier.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne à supprimer.");
            return;
        }

        panier.remove(selectedRow);
        rafraichirTable();
    }

    private void modifierLigne() {
        int selectedRow = tablePanier.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne à modifier.");
            return;
        }

        LigneCommande ligne = panier.get(selectedRow);
        String result = JOptionPane.showInputDialog(this,
                "Nouvelle quantité pour " + ligne.getProduit().getNom() + " :", ligne.getQuantite());

        if (result != null) {
            try {
                int nouvelleQte = Integer.parseInt(result);
                if (nouvelleQte <= 0) {
                    JOptionPane.showMessageDialog(this, "La quantité doit être positive.");
                    return;
                }

                // Vérifier Stock
                if (nouvelleQte > ligne.getProduit().getStockActuel()) {
                    JOptionPane.showMessageDialog(this,
                            "Stock insuffisant ! Disponible : " + ligne.getProduit().getStockActuel());
                    return;
                }

                ligne.setQuantite(nouvelleQte);
                ligne.setMontantLigne(nouvelleQte * ligne.getPrixUnitaire());
                rafraichirTable();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Quantité invalide.");
            }
        }
    }//Fin

    private void validerCommande() {
        if (panier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Panier vide !");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Confirmer la commande ?", "Validation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                commandeController.enregistrerCommande(panier);
                JOptionPane.showMessageDialog(this, "Commande validée avec succès !");
                panier.clear();
                rafraichirTable();
                chargerProduits(); // Recharger pour maj stocks affichés
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de la validation : " + e.getMessage());
            }
        }
    }
}
