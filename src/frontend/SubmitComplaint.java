
package frontend;

import backend.ComplaintService;
import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class SubmitComplaint extends JFrame {

    public SubmitComplaint(String studentEmail) {

        setTitle("Submit Complaint");
        setSize(500, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("Submit Your Complaint");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        JTextField titleField = new JTextField();

        JTextArea descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        String[] categories = {
            "CLASSROOM",
            "LABORATORY",
            "FACILITY",
            "ACADEMIC",
            "ADMINISTRATION"
        };

        JComboBox<String> categoryBox =
                new JComboBox<>(categories);

        JTextField departmentField = new JTextField();

        JButton submitButton = new JButton("Submit Complaint");
        JButton backButton = new JButton("Back");

        panel.add(heading);
        panel.add(new JLabel("Complaint Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));
        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);
        panel.add(new JLabel("Department:"));
        panel.add(departmentField);
        panel.add(submitButton);
        panel.add(backButton);

        submitButton.addActionListener(e -> {

            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            String department = departmentField.getText().trim();

            if (title.isEmpty()
                    || description.isEmpty()
                    || department.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "Please fill all fields."
                );
                return;
            }

            try {
                UserService userService = new UserService();

                String studentId =
                        userService.getStudentIdByEmail(studentEmail);

                if (studentId == null) {
                    JOptionPane.showMessageDialog(
                            this, "Student account not found."
                    );
                    return;
                }

                ComplaintService complaintService =
                        new ComplaintService();

                boolean saved = complaintService.submitComplaint(
                        title,
                        description,
                        category,
                        department,
                        studentId
                );

                if (saved) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Complaint submitted successfully!\nYour complaint has been saved."
                    );

                    titleField.setText("");
                    descriptionArea.setText("");
                    departmentField.setText("");

                } else {
                    JOptionPane.showMessageDialog(
                            this, "Complaint could not be submitted."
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

        backButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }
}


