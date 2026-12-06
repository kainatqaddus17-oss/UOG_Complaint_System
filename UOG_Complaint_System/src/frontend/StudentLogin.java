
package frontend;

import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class StudentLogin extends JFrame {

    public StudentLogin() {

        setTitle("Student Login - UOG");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel(
            "STUDENT LOGIN",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(24, 45, 75));
        heading.setBounds(80, 40, 340, 40);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setBounds(70, 120, 150, 25);

        JTextField emailField = new JTextField();
        emailField.setBounds(70, 150, 360, 35);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(70, 205, 150, 25);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(70, 235, 360, 35);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(70, 300, 360, 40);

        loginButton.setBackground(new Color(35, 105, 170));
        loginButton.setForeground(Color.WHITE);

        JButton registerButton =
            new JButton("CREATE NEW ACCOUNT");

        registerButton.setBounds(70, 350, 360, 35);

        JButton backButton = new JButton("BACK TO HOME");
        backButton.setBounds(70, 395, 360, 35);

        // REAL DATABASE LOGIN
        loginButton.addActionListener(e -> {

            String email = emailField.getText().trim();

            String password =
                new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter email and password."
                );

                return;
            }

            try {

                UserService userService = new UserService();

                boolean loginSuccessful =
                    userService.loginStudent(email, password);

                if (loginSuccessful) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Welcome to UOG Complaint Management System!"
                    );

                    dispose();

                    new StudentDashboard(email);

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Invalid email or password."
                    );
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Database login failed. Please check your connection.\n"
                    + ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // Registration navigation
        registerButton.addActionListener(e -> {
            dispose();
            new StudentRegistration();
        });

        // Back navigation
        backButton.addActionListener(e -> {
            dispose();
            new HomePage();
        });

        panel.add(heading);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(registerButton);
        panel.add(backButton);

        add(panel);
        setVisible(true);
    }
}

