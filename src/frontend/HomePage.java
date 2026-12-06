package frontend;
import java.awt.*;
import javax.swing.*;

public class HomePage extends JFrame {

    public HomePage() {

        setTitle("UOG Complaint Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(244, 248, 252));

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(new Color(24, 45, 75));

        JLabel university = new JLabel(
            "UNIVERSITY OF GUJRAT",
            SwingConstants.CENTER
        );

        university.setForeground(Color.WHITE);
        university.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel subtitle = new JLabel(
            "Complaint Management System",
            SwingConstants.CENTER
        );

        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 17));

        header.add(university);
        header.add(subtitle);

        // Center Panel
        JPanel center = new JPanel(new GridLayout(4, 1, 10, 15));

        center.setBackground(new Color(245, 248, 252));

        center.setBorder(
            BorderFactory.createEmptyBorder(45, 200, 45, 200)
        );

        JLabel welcome = new JLabel(
            "Welcome to Complaint Management Portal",
            SwingConstants.CENTER
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 22));

        JButton studentButton = new JButton("STUDENT LOGIN");
        JButton adminButton = new JButton("ADMIN LOGIN");
        JButton exitButton = new JButton("EXIT");

        studentButton.setBackground(new Color(35, 105, 170));
        studentButton.setForeground(Color.WHITE);

        adminButton.setBackground(new Color(24, 45, 75));
        adminButton.setForeground(Color.WHITE);

        exitButton.setBackground(new Color(210, 65, 65));
        exitButton.setForeground(Color.WHITE);

        center.add(welcome);
        center.add(studentButton);
        center.add(adminButton);
        center.add(exitButton);

        // Button Actions
       studentButton.addActionListener(e -> {
    new StudentLogin();
});


            adminButton.addActionListener(e -> {
    new AdminLogin();
});

        exitButton.addActionListener(e -> {
            System.exit(0);
        });

        // Footer
        JLabel footer = new JLabel(
            "Department of Software Engineering | UOG",
            SwingConstants.CENTER
        );

        footer.setPreferredSize(new Dimension(900, 40));

        // Add Components
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }
}
