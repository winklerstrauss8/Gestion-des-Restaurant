package projet.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import projet.entities.Commande;
import projet.entities.LigneCommande;
import projet.services.CommandeController;

public class PanelHistoriqueCommandes extends DashboardPanel {
	
    private CommandeController controller;
    private JTable tableCommandes;
    private DefaultTableModel modelCommandes;
    private JTextArea txtDetails;

    public PanelHistoriqueCommandes() {
        super("Historique des commandes", "Consultez et annulez les commandes passées.");
        this.controller = new CommandeController();

        JPanel root = getContentPanel();
        root.setLayout(new BorderLayout(10, 10));

        // Liste Commandes (Gauche)
        String[] cols = { "ID", "Date", "Total", "Etat" };
        modelCommandes = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableCommandes = new JTable(modelCommandes);
        tableCommandes.setRowHeight(30); // Plus grand
        tableCommandes.setFont(Theme.FONT_REGULAR);
        tableCommandes.getTableHeader().setFont(Theme.FONT_BOLD);
        tableCommandes.getSelectionModel().addListSelectionListener(e -> afficherDetails());

        JPanel pLeft = new JPanel(new BorderLayout());
        pLeft.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Historique des Commandes",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));
        pLeft.add(new JScrollPane(tableCommandes));
        pLeft.setPreferredSize(new Dimension(450, 0));

        // Détails (Droite)
        txtDetails = new JTextArea();
        txtDetails.setEditable(false);
        txtDetails.setFont(new Font("Monospaced", Font.PLAIN, 16)); // Plus grand pour la facture

        JPanel pRight = new JPanel(new BorderLayout());
        pRight.setBorder(BorderFactory.createTitledBorder("Détails de la commande"));
        pRight.add(new JScrollPane(txtDetails));

        // SplitPane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pLeft, pRight);
        split.setDividerLocation(450);
        root.add(split, BorderLayout.CENTER);

        // Refresh btn Mise à jour Ced
        JButton btnRef = new JButton("Rafraîchir");
        btnRef.addActionListener(e -> chargerCommandes());

        StyledButton btnAnnuler = new StyledButton("Annuler Commande", Theme.DANGER);
        btnAnnuler.addActionListener(e -> annulerCommande());

        JPanel pTop = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Aligned left
        pTop.setBackground(Theme.BACKGROUND);
        pTop.add(btnRef);
        pTop.add(btnAnnuler);//Fin

        root.add(pTop, BorderLayout.NORTH);

        chargerCommandes();
    }

    private void chargerCommandes() {
        modelCommandes.setRowCount(0);
        List<Commande> list = controller.listerCommandes();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (Commande c : list) {
            modelCommandes.addRow(new Object[] {
                    c.getId(),
                    sdf.format(c.getDateCommande()),
                    c.getTotal(),
                    c.getEtat()
            });
        }
    }

    private void afficherDetails() {
        int row = tableCommandes.getSelectedRow();
        if (row == -1) {
            txtDetails.setText("");
            return;
        }

        int id = (int) modelCommandes.getValueAt(row, 0);
        List<LigneCommande> lignes = controller.getLignesCommande(id);

        StringBuilder sb = new StringBuilder();
        sb.append("Commande N°: ").append(id).append("\n");
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-20s | %5s | %10s\n", "Produit", "Qté", "Total"));
        sb.append("------------------------------------------------\n");

        for (LigneCommande l : lignes) {
            sb.append(String.format("%-20s | %5d | %10.2f\n",
                    l.getProduit().getNom(),
                    l.getQuantite(),
                    l.getMontantLigne()));
        }
        sb.append("------------------------------------------------\n");
        txtDetails.setText(sb.toString());
    }

    //Mise à jour Ced
    private void annulerCommande() {
        int row = tableCommandes.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une commande à annuler.");
            return;
        }

        int id = (int) modelCommandes.getValueAt(row, 0);
        Object etatObj = modelCommandes.getValueAt(row, 3);
        String etatStr = (etatObj != null) ? etatObj.toString() : "";

        if ("ANNULÉE".equals(etatStr)) {
            JOptionPane.showMessageDialog(this, "Cette commande est déjà annulée.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment annuler la commande N°" + id + " ?\nCela restaurera le stock.",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.annulerCommande(id);
                JOptionPane.showMessageDialog(this, "Commande N°" + id + " annulée avec succès (Stock mis à jour).");
                chargerCommandes();
                txtDetails.setText("");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de l'annulation : " + e.getMessage());
            }
        }
    }

}
