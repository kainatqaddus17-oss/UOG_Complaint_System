
package frontend;

import backend.ComplaintService;
import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class UpdateComplaintStatus extends JFrame {

    public UpdateComplaintStatus(String adminEmail) {

        setTitle("Update Complaint Status");
        setSize(450, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel heading = new JLabel("Update Complaint Status");
        heading.setFont(new Font("Arial", Font.BOLD, 21));

        JTextField complaintIdField = new JTextField();

        String[] statuses = {
            "PENDING",
            "IN_PROGRESS",
            "RESOLVED"
        };

        JComboBox<String> statusBox =
                new JComboBox<>(statuses);

        JTextArea responseArea = new JTextArea(3, 20);
        responseArea.setLineWrap(true);
        responseArea.setWrapStyleWord(true);

        JButton updateButton = new JButton("Update Status");
        JButton closeButton = new JButton("Close");

        panel.add(heading);
        panel.add(new JLabel("Complaint ID:"));
        panel.add(complaintIdField);
        panel.add(new JLabel("Select New Status:"));
        panel.add(statusBox);
        panel.add(new JLabel("Admin Response:"));
        panel.add(new JScrollPane(responseArea));
        panel.add(updateButton);
        panel.add(closeButton);

        updateButton.addActionListener(e -> {

            String id = complaintIdField.getText().trim();
            String status = (String) statusBox.getSelectedItem();
            String response = responseArea.getText().trim();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Please enter Complaint ID."
                );
                return;
            }

            if (response.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Please enter Admin Response."
                );
                return;
            }

            try {

                UserService userService = new UserService();

                String adminId =
                        userService.getAdminIdByEmail(adminEmail);

                if (adminId == null) {
                    JOptionPane.showMessageDialog(
                            this, "Admin account not found."
                    );
                    return;
                }

                ComplaintService complaintService =
                        new ComplaintService();

                boolean updated =
                        complaintService.updateComplaintStatus(
                                id, status, adminId, response
                        );

                if (updated) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Complaint status updated successfully!"
                    );

                    complaintIdField.setText("");
                    responseArea.setText("");

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Complaint ID not found."
                    );
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database Error:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        closeButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }
}

