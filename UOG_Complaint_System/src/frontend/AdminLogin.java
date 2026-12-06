
package frontend;

import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class AdminLogin extends JFrame {

    public AdminLogin() {

        setTitle("Admin Login - UOG Complaint System");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 10, 10));
        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel heading = new JLabel("Admin Login");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton backButton = new JButton("Back");

        panel.add(heading);
        panel.add(new JLabel("Admin Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(backButton);

        loginButton.addActionListener(e -> {

            String email = emailField.getText().trim();
            String password =
                    new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "Please enter email and password."
                );
                return;
            }

            try {

                UserService userService = new UserService();

                boolean loginSuccessful =
                        userService.loginAdmin(email, password);

                if (loginSuccessful) {

                    JOptionPane.showMessageDialog(
                            this, "Admin login successful!"
                    );

                    dispose();
                    new AdminDashboard(email);

                } else {

                    JOptionPane.showMessageDialog(
                            this, "Invalid admin email or password."
                    );
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database Error:\n" + ex.getMessage(),
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        backButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }
}
