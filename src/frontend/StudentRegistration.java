
package frontend;

import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class StudentRegistration extends JFrame {

    public StudentRegistration() {

        setTitle("Student Registration - UOG");
        setSize(550, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel(
            "STUDENT REGISTRATION",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(24, 45, 75));
        heading.setBounds(50, 30, 450, 40);

        // Full Name
        JLabel nameLabel = new JLabel("Full Name");
        nameLabel.setBounds(80, 100, 350, 25);

        JTextField nameField = new JTextField();
        nameField.setBounds(80, 125, 390, 35);

        // Email
        JLabel emailLabel = new JLabel("University Email");
        emailLabel.setBounds(80, 175, 350, 25);

        JTextField emailField = new JTextField();
        emailField.setBounds(80, 200, 390, 35);

        // Password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(80, 250, 350, 25);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(80, 275, 390, 35);

        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password");
        confirmLabel.setBounds(80, 325, 350, 25);

        JPasswordField confirmField = new JPasswordField();
        confirmField.setBounds(80, 350, 390, 35);

        // Register Button
        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(80, 410, 390, 40);

        registerButton.setBackground(new Color(35, 105, 170));
        registerButton.setForeground(Color.WHITE);

        // Back Button
        JButton backButton = new JButton("BACK TO LOGIN");
        backButton.setBounds(80, 465, 390, 35);

        // Registration and database connection
        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            String password =
                new String(passwordField.getPassword());

            String confirmPassword =
                new String(confirmField.getPassword());

            if (name.isEmpty() || email.isEmpty()
                    || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please fill all fields."
                );

            } else if (!email.contains("@")
                    || !email.contains(".")) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address."
                );

            } else if (password.length() < 8) {

                JOptionPane.showMessageDialog(
                    this,
                    "Password must contain at least 8 characters."
                );

            } else if (!password.equals(confirmPassword)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match."
                );

            } else {

                try {

                    UserService userService = new UserService();

                    boolean registered =
                        userService.registerStudent(
                            name, email, password
                        );

                    if (registered) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Registration successful! Your account has been created."
                        );

                        dispose();
                        new StudentLogin();

                    } else {

                        JOptionPane.showMessageDialog(
                            this,
                            "Registration could not be completed."
                        );
                    }

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Registration failed. Check your database connection or whether this email is already registered.\n"
                        + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        // Back action
        backButton.addActionListener(e -> {
            dispose();
            new StudentLogin();
        });

        panel.add(heading);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(confirmLabel);
        panel.add(confirmField);
        panel.add(registerButton);
        panel.add(backButton);

        add(panel);
        setVisible(true);
    }
}
