
package backend;

import java.sql.SQLException;
import javax.swing.*;

public class CreateAdmin {

    public static void main(String[] args) {

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        Object[] fields = {
            "Admin Name:", nameField,
            "Admin Email:", emailField,
            "Admin Password (minimum 8 characters):", passwordField
        };

        int result = JOptionPane.showConfirmDialog(
                null,
                fields,
                "Create UOG Admin Account",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {

            UserService userService = new UserService();

            boolean created =
                    userService.registerAdmin(name, email, password);

            if (created) {
                JOptionPane.showMessageDialog(
                        null, "Admin account created successfully!"
                );
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Please enter valid details. Password must be at least 8 characters."
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    "Admin creation failed:\n" + ex.getMessage()
            );
        }
    }
}

