
package frontend;

import backend.ComplaintService;
import backend.UserService;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TrackComplaints extends JFrame {

    public TrackComplaints(String studentEmail) {

        setTitle("Track My Complaints");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("My Complaints Status");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
            "Complaint ID", "Title", "Category", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);

        JButton detailsButton = new JButton("View Details");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        UserService userService = new UserService();
        ComplaintService complaintService = new ComplaintService();

        String studentId;

        try {
            studentId = userService.getStudentIdByEmail(studentEmail);

            if (studentId == null) {
                JOptionPane.showMessageDialog(
                    this, "Student account not found."
                );
                dispose();
                return;
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this, "Database Error:\n" + ex.getMessage()
            );
            dispose();
            return;
        }

        // Load complaints
        Runnable loadComplaints = () -> {

            model.setRowCount(0);

            try {
                List<Object[]> complaints =
                    complaintService.getStudentComplaints(studentId);

                for (Object[] complaint : complaints) {
                    model.addRow(complaint);
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this, "Database Error:\n" + ex.getMessage()
                );
            }
        };

        loadComplaints.run();

        // View complaint details
        detailsButton.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(
                    this, "Please select a complaint first."
                );
                return;
            }

            String complaintId =
                model.getValueAt(selectedRow, 0).toString();

            try {
                Object[] details =
                    complaintService.getStudentComplaintDetails(
                        complaintId, studentId
                    );

                if (details == null) {
                    JOptionPane.showMessageDialog(
                        this, "Complaint not found."
                    );
                    return;
                }

                JTextArea textArea = new JTextArea(14, 35);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);

                textArea.setText(
                    "Complaint Title: " + details[0] +
                    "\nDescription: " + details[1] +
                    "\nCategory: " + details[2] +
                    "\nStatus: " + details[3] +
                    "\nAdmin Response: " +
                    (details[4] == null
                        ? "No response yet" : details[4]) +
                    "\nCreated At: " + details[5]
                );

                textArea.setCaretPosition(0);

                JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(textArea),
                    "My Complaint Details",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this, "Database Error:\n" + ex.getMessage()
                );
            }
        });

        refreshButton.addActionListener(e -> loadComplaints.run());
        backButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(detailsButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }
}
