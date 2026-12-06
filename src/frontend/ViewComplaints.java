
package frontend;

import backend.ComplaintService;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ViewComplaints extends JFrame {

    public ViewComplaints() {

        setTitle("View All Complaints");
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("All Student Complaints");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
            "Complaint ID",
            "Complaint Title",
            "Student Name",
            "Category",
            "Department",
            "Status"
        };

        DefaultTableModel model =
            new DefaultTableModel(columns, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(130);

        JButton detailsButton = new JButton("View Details");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        ComplaintService complaintService =
            new ComplaintService();

        // Load complaints
        Runnable loadComplaints = () -> {

            model.setRowCount(0);

            try {
                List<Object[]> complaints =
                    complaintService.getAllComplaints();

                for (Object[] complaint : complaints) {
                    model.addRow(complaint);
                }

                if (complaints.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        this, "No complaints found."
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
        };

        loadComplaints.run();

        // View complete complaint details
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
                    complaintService.getComplaintDetails(complaintId);

                if (details == null) {
                    JOptionPane.showMessageDialog(
                        this, "Complaint not found."
                    );
                    return;
                }

                JTextArea textArea = new JTextArea(15, 40);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);

                textArea.setText(
                    "Complaint ID: " + details[0] +
                    "\nTitle: " + details[1] +
                    "\nDescription: " + details[2] +
                    "\nStudent Name: " + details[3] +
                    "\nCategory: " + details[4] +
                    "\nDepartment: " + details[5] +
                    "\nStatus: " + details[6] +
                    "\nAdmin Response: " +
                    (details[7] == null ? "No response yet" : details[7]) +
                    "\nCreated At: " + details[8]
                );

                textArea.setCaretPosition(0);

                JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(textArea),
                    "Complaint Details",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Database Error:\n" + ex.getMessage()
                );
            }
        });

        refreshButton.addActionListener(e -> loadComplaints.run());

        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(detailsButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }
}
