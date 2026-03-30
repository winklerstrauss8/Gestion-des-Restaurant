package projet.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import projet.entities.Utilisateur;

public class FenetrePrincipale extends JFrame {
    
    private JPanel contentArea;
    private final Utilisateur currentUser;
    private JLabel lblClock;

    public FenetrePrincipale(Utilisateur currentUser) {
        this.currentUser = currentUser;
        setTitle("Gestion Restaurant - Accueil");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Theme.BACKGROUND);
        setContentPane(mainContainer);

        initHeader(mainContainer);
        initSidebar(mainContainer);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BACKGROUND);
        contentArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainContainer.add(contentArea, BorderLayout.CENTER);

        showWelcomeScreen();
    }

    private void initHeader(JPanel container) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel lblApp = new JLabel("RESTO IAI - Tableau de bord");
        lblApp.setForeground(Color.WHITE);
        lblApp.setFont(Theme.FONT_TITLE.deriveFont(22f));
        header.add(lblApp, BorderLayout.WEST);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 0);

        JLabel lblUser = new JLabel();
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(Theme.FONT_SMALL.deriveFont(Font.BOLD));
        String name = (currentUser != null && currentUser.getLogin() != null) ? currentUser.getLogin() : "Invité";
        String role = (currentUser != null && currentUser.getRole() != null) ? currentUser.getRole() : "-";
        lblUser.setText("Connecté : " + name + " (" + role + ")");

        lblClock = new JLabel();
        lblClock.setForeground(new Color(220, 220, 220));
        lblClock.setFont(Theme.FONT_SMALL);

        JButton btnLogout = new JButton("Déconnexion");
        btnLogout.setFont(Theme.FONT_SMALL);
        btnLogout.setForeground(Theme.PRIMARY_DARK);
        btnLogout.setBackground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> System.exit(0));

        gbc.gridx = 0;
        gbc.gridy = 0;
        right.add(lblUser, gbc);

        gbc.gridx = 1;
        right.add(lblClock, gbc);

        gbc.gridx = 2;
        right.add(btnLogout, gbc);

        header.add(right, BorderLayout.EAST);

        container.add(header, BorderLayout.NORTH);

        Timer t = new Timer(1000, e -> {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            String txt = now.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            lblClock.setText(txt);
        });
        t.setInitialDelay(0);
        t.start();
    }

    private void initSidebar(JPanel container) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(38, 50, 56));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel lblTitle = new JLabel("RESTO IAI");
        lblTitle.setFont(Theme.FONT_TITLE.deriveFont(22f));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblTitle);
        sidebar.add(Box.createVerticalStrut(24));

        addSidebarSection(sidebar, "DONNÉES");
        addSidebarButton(sidebar, "Catégories", e -> showView(new PanelCategories()));
        addSidebarButton(sidebar, "Produits", e -> showView(new PanelProduits()));

        sidebar.add(Box.createVerticalStrut(15));
        addSidebarSection(sidebar, "OPÉRATIONS");
        addSidebarButton(sidebar, "Nouvelle Commande", e -> showView(new PanelCommandes()));
        addSidebarButton(sidebar, "Mouvements Stock", e -> showView(new PanelStock()));

        sidebar.add(Box.createVerticalStrut(15));
        addSidebarSection(sidebar, "SUIVI");
        addSidebarButton(sidebar, "Historique Commandes", e -> showView(new PanelHistoriqueCommandes()));
        addSidebarButton(sidebar, "Tableau de Bord", e -> showView(new PanelStatistiques()));

        sidebar.add(Box.createVerticalStrut(15));
        if (isAdmin()) {
            addSidebarSection(sidebar, "ADMINISTRATION");
            addSidebarButton(sidebar, "Utilisateurs", e -> showView(new PanelUtilisateurs()));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton btnQuit = new JButton("Quitter");
        btnQuit.setFont(Theme.FONT_SMALL);
        btnQuit.setForeground(Color.WHITE);
        btnQuit.setBackground(new Color(55, 71, 79));
        btnQuit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnQuit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnQuit.setFocusPainted(false);
        btnQuit.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnQuit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuit.setHorizontalAlignment(SwingConstants.LEFT);
        btnQuit.addActionListener(e -> System.exit(0));
        sidebar.add(btnQuit);

        container.add(sidebar, BorderLayout.WEST);
    }

    private void addSidebarSection(JPanel sidebar, String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.FONT_SMALL.deriveFont(Font.BOLD));
        lbl.setForeground(new Color(176, 190, 197));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lbl);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void addSidebarButton(JPanel sidebar, String text, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_REGULAR);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(69, 90, 100));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);

        btn.addActionListener(action);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void showView(JPanel view) {
        contentArea.removeAll();
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BACKGROUND);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        wrapper.add(view, BorderLayout.CENTER);

        contentArea.add(wrapper, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void showWelcomeScreen() {
        JPanel accueil = new JPanel(new BorderLayout());
        accueil.setBackground(Theme.PANEL_BG);
        accueil.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        String who = (currentUser != null && currentUser.getLogin() != null) ? (" (" + currentUser.getLogin() + ")") : "";
        JLabel lbl = new JLabel("Bienvenue dans le Système" + who, SwingConstants.CENTER);
        lbl.setFont(Theme.FONT_TITLE.deriveFont(30f));
        lbl.setForeground(Theme.PRIMARY);

        JLabel lblSub = new JLabel("Sélectionnez une section dans le menu à gauche pour commencer.", SwingConstants.CENTER);
        lblSub.setFont(Theme.FONT_REGULAR);
        lblSub.setForeground(Theme.TEXT_SECONDARY);

        accueil.add(lbl, BorderLayout.CENTER);
        accueil.add(lblSub, BorderLayout.SOUTH);
        showView(accueil);
    }

    private boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }
}
