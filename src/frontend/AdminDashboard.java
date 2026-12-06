
package frontend;

import backend.ComplaintService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class AdminDashboard extends JFrame {

    private String adminEmail;

    public AdminDashboard(String adminEmail) {

        this.adminEmail = adminEmail;

        setTitle("Admin Dashboard - UOG");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(45, 52, 90));

        JLabel heading = new JLabel(
            "UOG Complaint Management - Admin"
        );

        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        header.add(heading);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(5, 1, 10, 10));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        );

        JButton dashboardButton = new JButton("Dashboard");
        JButton viewButton = new JButton("View Complaints");
        JButton updateButton = new JButton("Update Status");
        JButton profileButton = new JButton("My Profile");
        JButton logoutButton = new JButton("Logout");

        sidebar.add(dashboardButton);
        sidebar.add(viewButton);
        sidebar.add(updateButton);
        sidebar.add(profileButton);
        sidebar.add(logoutButton);

        // Main content
        JPanel content = new JPanel(new BorderLayout(20, 30));
        content.setBorder(
            BorderFactory.createEmptyBorder(35, 30, 30, 30)
        );

        JLabel welcome = new JLabel(
            "Welcome, Admin!",
            SwingConstants.CENTER
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel info = new JLabel(
            "Manage and monitor student complaints here.",
            SwingConstants.CENTER
        );

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.add(welcome);
        topPanel.add(info);

        // Get complaint statistics
        int pending = 0;
        int inProgress = 0;
        int resolved = 0;
        int total = 0;

        try {

            ComplaintService service = new ComplaintService();

            int[] summary = service.getAdminComplaintSummary();

            pending = summary[0];
            inProgress = summary[1];
            resolved = summary[2];

            total = pending + inProgress + resolved;

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load complaint statistics:\n"
                    + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        // Statistics cards
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));

        cards.add(createCard(
            "Total Complaints", String.valueOf(total)
        ));

        cards.add(createCard(
            "Pending Complaints", String.valueOf(pending)
        ));

        cards.add(createCard(
            "In Progress", String.valueOf(inProgress)
        ));

        cards.add(createCard(
            "Resolved Complaints", String.valueOf(resolved)
        ));

        content.add(topPanel, BorderLayout.NORTH);
        content.add(cards, BorderLayout.CENTER);

        // Button actions
        dashboardButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this, "You are already on Admin Dashboard."
            );
        });

        viewButton.addActionListener(e -> {
            new ViewComplaints();
        });

        updateButton.addActionListener(e -> {
            new UpdateComplaintStatus(adminEmail);
        });

        profileButton.addActionListener(e -> {
            new AdminProfile(adminEmail);
        });

        logoutButton.addActionListener(e -> {
            dispose();
            new HomePage();
        });

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    // Reusable statistics card
    private JPanel createCard(String title, String value) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 10));

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(210, 220, 230)
                ),
                BorderFactory.createEmptyBorder(25, 20, 25, 20)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(45, 52, 90));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }
}
