
package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ComplaintService {

    // 1. Submit a new complaint
    public boolean submitComplaint(
            String title,
            String description,
            String category,
            String department,
            String studentId) throws SQLException {

        if (title == null || title.trim().isEmpty()
                || description == null || description.trim().isEmpty()
                || category == null || studentId == null) {
            return false;
        }

        String complaintId = "C" + UUID.randomUUID()
                .toString().replace("-", "")
                .substring(0, 12).toUpperCase();

        String sql = "INSERT INTO complaints "
                + "(complaint_id, title, description, category, "
                + "status, student_id, department) "
                + "VALUES (?, ?, ?, ?, 'PENDING', ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, complaintId);
            pst.setString(2, title.trim());
            pst.setString(3, description.trim());
            pst.setString(4, category);
            pst.setString(5, studentId);
            pst.setString(6, department);

            return pst.executeUpdate() > 0;
        }
    }

    // 2. Get complaints of a particular student
    public List<Object[]> getStudentComplaints(String studentId)
            throws SQLException {

        List<Object[]> complaints = new ArrayList<>();

        String sql = "SELECT complaint_id, title, category, status "
                + "FROM complaints WHERE student_id = ? "
                + "ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, studentId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                        rs.getString("complaint_id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        rs.getString("status")
                    };
                    complaints.add(row);
                }
            }
        }

        return complaints;
    }

    // 3. Get all complaints for Admin
    public List<Object[]> getAllComplaints()
            throws SQLException {

        List<Object[]> complaints = new ArrayList<>();

        String sql = "SELECT c.complaint_id, c.title, "
                + "u.name, c.category, c.department, c.status "
                + "FROM complaints c "
                + "JOIN users u ON c.student_id = u.user_id "
                + "ORDER BY c.created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getString("complaint_id"),
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getString("department"),
                    rs.getString("status")
                };
                complaints.add(row);
            }
        }

        return complaints;
    }

    // 4. Update complaint status and save history
    public boolean updateComplaintStatus(
            String complaintId,
            String newStatus,
            String adminId,
            String adminResponse) throws SQLException {

        if (complaintId == null || complaintId.trim().isEmpty()
                || newStatus == null || adminId == null) {
            return false;
        }

        if (!newStatus.equals("PENDING")
                && !newStatus.equals("IN_PROGRESS")
                && !newStatus.equals("RESOLVED")) {
            return false;
        }

        String selectSql =
                "SELECT status FROM complaints WHERE complaint_id = ?";

        String updateSql =
                "UPDATE complaints SET status = ?, admin_response = ? "
                + "WHERE complaint_id = ?";

        String historySql =
                "INSERT INTO complaint_history "
                + "(complaint_id, admin_id, old_status, new_status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String oldStatus;

                try (PreparedStatement pst =
                        con.prepareStatement(selectSql)) {

                    pst.setString(1, complaintId.trim());

                    try (ResultSet rs = pst.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        oldStatus = rs.getString("status");
                    }
                }

                try (PreparedStatement pst =
                        con.prepareStatement(updateSql)) {

                    pst.setString(1, newStatus);
                    pst.setString(2, adminResponse);
                    pst.setString(3, complaintId.trim());

                    if (pst.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement pst =
                        con.prepareStatement(historySql)) {

                    pst.setString(1, complaintId.trim());
                    pst.setString(2, adminId);
                    pst.setString(3, oldStatus);
                    pst.setString(4, newStatus);
                    pst.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // 5. Student complaint summary
    public int[] getStudentComplaintSummary(String studentId)
            throws SQLException {

        int[] summary = new int[3];

        String sql = "SELECT status, COUNT(*) AS total "
                + "FROM complaints WHERE student_id = ? "
                + "GROUP BY status";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, studentId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    int total = rs.getInt("total");

                    if ("PENDING".equals(status)) {
                        summary[0] = total;
                    } else if ("IN_PROGRESS".equals(status)) {
                        summary[1] = total;
                    } else if ("RESOLVED".equals(status)) {
                        summary[2] = total;
                    }
                }
            }
        }

        return summary;
    }

    // 6. Admin complaint summary
    public int[] getAdminComplaintSummary() throws SQLException {

        int[] summary = new int[3];

        String sql = "SELECT status, COUNT(*) AS total "
                + "FROM complaints GROUP BY status";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                String status = rs.getString("status");
                int total = rs.getInt("total");

                if ("PENDING".equals(status)) {
                    summary[0] = total;
                } else if ("IN_PROGRESS".equals(status)) {
                    summary[1] = total;
                } else if ("RESOLVED".equals(status)) {
                    summary[2] = total;
                }
            }
        }

        return summary;
    }

    // 7. Get complete details for Admin
    public Object[] getComplaintDetails(String complaintId)
            throws SQLException {

        String sql = "SELECT c.complaint_id, c.title, c.description, "
                + "c.category, c.department, c.status, "
                + "c.admin_response, c.created_at, u.name "
                + "FROM complaints c "
                + "JOIN users u ON c.student_id = u.user_id "
                + "WHERE c.complaint_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, complaintId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                        rs.getString("complaint_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("department"),
                        rs.getString("status"),
                        rs.getString("admin_response"),
                        rs.getTimestamp("created_at")
                    };
                }
            }
        }

        return null;
    }

    // 8. Get complete details for Student
    public Object[] getStudentComplaintDetails(
            String complaintId, String studentId) throws SQLException {

        String sql = "SELECT title, description, category, status, "
                + "admin_response, created_at "
                + "FROM complaints "
                + "WHERE complaint_id = ? AND student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, complaintId);
            pst.setString(2, studentId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getString("status"),
                        rs.getString("admin_response"),
                        rs.getTimestamp("created_at")
                    };
                }
            }
        }

        return null;
    }
}
