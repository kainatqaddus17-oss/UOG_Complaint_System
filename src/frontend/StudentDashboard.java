
package frontend;

import backend.ComplaintService;
import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class StudentDashboard extends JFrame {

    public StudentDashboard(String studentEmail) {

        setTitle("Student Dashboard - UOG");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 248, 252));

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(6, 1, 5, 15));
        sidebar.setBackground(new Color(24, 45, 75));
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(30, 15, 30, 15)
        );

        JLabel logo = new JLabel("UOG PORTAL", SwingConstants.CENTER);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 21));

        JButton homeButton = new JButton("Dashboard");
        JButton submitButton = new JButton("Submit Complaint");
        JButton trackButton = new JButton("Track Complaints");
        JButton profileButton = new JButton("My Profile");
        JButton logoutButton = new JButton("Logout");

        sidebar.add(logo);
        sidebar.add(homeButton);
        sidebar.add(submitButton);
        sidebar.add(trackButton);
        sidebar.add(profileButton);
        sidebar.add(logoutButton);

        // Main content
        JPanel content = new JPanel(new BorderLayout(15, 20));
        content.setBackground(new Color(245, 248, 252));
        content.setBorder(
            BorderFactory.createEmptyBorder(35, 35, 35, 35)
        );

        JLabel heading = new JLabel("Student Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(24, 45, 75));

        JLabel welcome = new JLabel("Welcome! " + studentEmail);
        welcome.setFont(new Font("Arial", Font.PLAIN, 17));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(new Color(245, 248, 252));

        topPanel.add(heading);
        topPanel.add(welcome);

        // Get student complaint summary
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setBackground(new Color(245, 248, 252));

        int total = 0;
        int pending = 0;
        int inProgress = 0;
        int resolved = 0;

        try {

            UserService userService = new UserService();

            String studentId =
                userService.getStudentIdByEmail(studentEmail);

            if (studentId != null) {

                ComplaintService complaintService =
                    new ComplaintService();

                int[] summary =
                    complaintService.getStudentComplaintSummary(studentId);

                pending = summary[0];
                inProgress = summary[1];
                resolved = summary[2];

                total = pending + inProgress + resolved;
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load complaint summary:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        // Four dashboard cards
        cards.add(createCard("Total Complaints", String.valueOf(total)));
        cards.add(createCard("Pending", String.valueOf(pending)));
        cards.add(createCard("In Progress", String.valueOf(inProgress)));
        cards.add(createCard("Resolved", String.valueOf(resolved)));

        JLabel message = new JLabel(
            "Use the sidebar to manage your complaints.",
            SwingConstants.CENTER
        );

        message.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 30));
        centerPanel.setBackground(new Color(245, 248, 252));

        centerPanel.add(cards, BorderLayout.CENTER);
        centerPanel.add(message, BorderLayout.SOUTH);

        content.add(topPanel, BorderLayout.NORTH);
        content.add(centerPanel, BorderLayout.CENTER);

        // Button actions
        homeButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this, "You are already on Dashboard."
            );
        });

        submitButton.addActionListener(e -> {
            new SubmitComplaint(studentEmail);
        });

        trackButton.addActionListener(e -> {
            new TrackComplaints(studentEmail);
        });

        profileButton.addActionListener(e -> {
            new MyProfile(studentEmail);
        });

        logoutButton.addActionListener(e -> {
            dispose();
            new HomePage();
        });

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    // Dashboard card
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
        titleLabel.setFont(new Font("Arial", Font.BOLD, 19));
        titleLabel.setForeground(new Color(24, 45, 75));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(new Color(40, 100, 160));

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }
}
