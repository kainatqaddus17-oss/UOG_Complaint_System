
package frontend;

import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class MyProfile extends JFrame {

    public MyProfile(String studentEmail) {

        setTitle("My Profile");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel heading = new JLabel("My Profile");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel nameLabel = new JLabel("Student Name: Loading...");
        JLabel emailLabel = new JLabel("Email: " + studentEmail);
        JLabel roleLabel = new JLabel("Role: Student");

        JButton backButton = new JButton("Back");

        try {
            UserService userService = new UserService();

            String studentName =
                userService.getStudentNameByEmail(studentEmail);

            if (studentName != null) {
                nameLabel.setText("Student Name: " + studentName);
            } else {
                nameLabel.setText("Student Name: Not Found");
            }

        } catch (SQLException ex) {
            nameLabel.setText("Student Name: Database Error");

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
