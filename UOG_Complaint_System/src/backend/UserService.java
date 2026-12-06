
package backend;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserService {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // STUDENT REGISTRATION
    public boolean registerStudent(
            String name, String email, String password)
            throws SQLException {

        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.length() < 8) {
            return false;
        }

        String userId = "U" + UUID.randomUUID()
                .toString().replace("-", "")
                .substring(0, 12).toUpperCase();

        String sql = "INSERT INTO users "
                + "(user_id, name, email, password_hash, role) "
                + "VALUES (?, ?, ?, ?, ?)";

        String hashedPassword = hashPassword(password);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, userId);
            pst.setString(2, name.trim());
            pst.setString(3, email.trim().toLowerCase());
            pst.setString(4, hashedPassword);
            pst.setString(5, "STUDENT");

            return pst.executeUpdate() > 0;
        }
    } 

public boolean registerAdmin(String name, String email, String password)
        throws SQLException {

    if (name == null || name.trim().isEmpty()
            || email == null || email.trim().isEmpty()
            || password == null || password.length() < 8) {
        return false;
    }

    String userId = "A" + UUID.randomUUID()
            .toString().replace("-", "")
            .substring(0, 12).toUpperCase();

    String sql = "INSERT INTO users "
            + "(user_id, name, email, password_hash, role) "
            + "VALUES (?, ?, ?, ?, 'ADMIN')";

    String hashedPassword = hashPassword(password);

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, userId);
        pst.setString(2, name.trim());
        pst.setString(3, email.trim().toLowerCase());
        pst.setString(4, hashedPassword);

        return pst.executeUpdate() > 0;
    }
}


    // STUDENT LOGIN
    public boolean loginStudent(String email, String password)
            throws SQLException {

        return authenticate(email, password, "STUDENT");
    }

    // ADMIN LOGIN
    public boolean loginAdmin(String email, String password)
            throws SQLException {

        return authenticate(email, password, "ADMIN");
    }

    // COMMON LOGIN METHOD
    private boolean authenticate(
            String email, String password, String expectedRole)
            throws SQLException {

        if (email == null || password == null
                || email.trim().isEmpty() || password.isEmpty()) {
            return false;
        }

        String sql = "SELECT password_hash, role "
                + "FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = pst.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                String storedHash = rs.getString("password_hash");
                String role = rs.getString("role");

                if (!expectedRole.equals(role)) {
                    return false;
                }

                return verifyPassword(password, storedHash);
            }
        }
    }

    // PASSWORD HASHING
    private String hashPassword(String password)
            throws SQLException {

        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            byte[] hash = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            spec.clearPassword();

            return "PBKDF2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt)
                    + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            throw new SQLException("Password hashing failed.", e);
        }
    }

    // PASSWORD VERIFICATION
    private boolean verifyPassword(
            String password, String storedHash)
            throws SQLException {

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] originalHash = Base64.getDecoder().decode(parts[3]);

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    originalHash.length * 8
            );

            byte[] enteredHash = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            spec.clearPassword();

            return MessageDigest.isEqual(originalHash, enteredHash);

        } catch (GeneralSecurityException
                | IllegalArgumentException e) {

            throw new SQLException("Password verification failed.", e);
        }
    } 

public String getStudentIdByEmail(String email) throws SQLException {

    String sql = "SELECT user_id FROM users WHERE email = ? AND role = 'STUDENT'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, email.trim().toLowerCase());

        try (ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                return rs.getString("user_id");
            }
        }
    }

    return null;
}

public String getAdminIdByEmail(String email) throws SQLException {

    String sql = "SELECT user_id FROM users "
            + "WHERE email = ? AND role = 'ADMIN'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, email.trim().toLowerCase());

        try (ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                return rs.getString("user_id");
            }
        }
    }

    return null;
}
public String getStudentNameByEmail(String email)
        throws SQLException {

    String sql = "SELECT name FROM users "
               + "WHERE email = ? AND role = 'STUDENT'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, email);

        try (ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                return rs.getString("name");
            }
        }
    }

    return null;
}
public String getAdminNameByEmail(String email)
        throws SQLException {

    String sql = "SELECT name FROM users "
               + "WHERE email = ? AND role = 'ADMIN'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, email);

        try (ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                return rs.getString("name");
            }
        }
    }

    return null;
}
}

