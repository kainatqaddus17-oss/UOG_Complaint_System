
package frontend;

import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class AdminProfile extends JFrame {

    public AdminProfile(String adminEmail) {

        setTitle("Admin Profile - UOG");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 12, 12));

        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel heading = new JLabel("Admin Profile");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel nameLabel =
            new JLabel("Admin Name: Loading...");

        JLabel emailLabel =
            new JLabel("Admin Email: " + adminEmail);

        JLabel roleLabel =
            new JLabel("Role: Administrator");

        JButton backButton = new JButton("Back");

        try {

            UserService userService = new UserService();

            String adminName =
                userService.getAdminNameByEmail(adminEmail);

            if (adminName != null) {
                nameLabel.setText("Admin Name: " + adminName);
            } else {
                nameLabel.setText("Admin Name: Not Found");
            }

        } catch (SQLException ex) {

            nameLabel.setText("Admin Name: Database Error");

            JOptionPane.showMessageDialog(
                this,
                "Database Error: " + ex.getMessage()
            );
        }

        backButton.addActionListener(e -> dispose());

        panel.add(heading);
        panel.add(nameLabel);
        panel.add(emailLabel);
        panel.add(roleLabel);
        panel.add(backButton);

        add(panel);
        setVisible(true);
    }
}
