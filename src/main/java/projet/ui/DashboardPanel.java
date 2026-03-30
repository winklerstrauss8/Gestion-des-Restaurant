package projet.ui;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardPanel extends JPanel {

    private final JPanel contentPanel;

    public DashboardPanel(String title, String subtitle) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        JLabel lblTitle = new JLabel(title, SwingConstants.LEFT);
        lblTitle.setFont(Theme.FONT_TITLE.deriveFont(22f));
        lblTitle.setForeground(Theme.PRIMARY_DARK);

        JLabel lblSubtitle = new JLabel(subtitle, SwingConstants.LEFT);
        lblSubtitle.setFont(Theme.FONT_SMALL);
        lblSubtitle.setForeground(Theme.TEXT_SECONDARY);

        JPanel titleWrapper = new JPanel(new BorderLayout());
        titleWrapper.setOpaque(false);
        titleWrapper.add(lblTitle, BorderLayout.NORTH);
        titleWrapper.add(lblSubtitle, BorderLayout.SOUTH);

        header.add(titleWrapper, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Theme.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        add(contentPanel, BorderLayout.CENTER);
    }

    protected JPanel getContentPanel() {
        return contentPanel;
    }
}

