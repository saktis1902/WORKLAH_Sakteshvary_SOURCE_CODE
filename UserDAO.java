
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.util.Base64;

import model.User;
import model.Student;
import model.Employer;
import model.Admin;

public class UserDAO {

    // =====================================
    // 1. HASH PASSWORD
    // =====================================

    private String hashPassword(String password) {

        try {
            byte[] salt = new byte[16];

            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);

            KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                65536,
                256
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }


    // =====================================
    // 2. VERIFY PASSWORD
    // =====================================

    private boolean verifyPassword(String password, String storedPassword) {

        try {
            String[] parts = storedPassword.split(":");

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] originalHash = Base64.getDecoder().decode(parts[1]);

            KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                65536,
                256
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] newHash = factory.generateSecret(spec).getEncoded();

            if (newHash.length != originalHash.length) {
                return false;
            }

            int difference = 0;

            for (int i = 0; i < newHash.length; i++) {
                difference |= newHash[i] ^ originalHash[i];
            }

            return difference == 0;

        } catch (Exception e) {
            return false;
        }
    }


    // =====================================
    // 3. REGISTER STUDENT
    // =====================================

    public boolean registerStudent(
            String fullName,
            String email,
            String password,
            String matricNo,
            String course,
            String skills,
            String interests) {

        String userSQL =
            "INSERT INTO users (full_name, email, password, role, is_active) "
            + "VALUES (?, ?, ?, 'STUDENT', TRUE)";

        String profileSQL =
            "INSERT INTO student_profiles "
            + "(user_id, matric_no, course, skills, interests) "
            + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement ps = conn.prepareStatement(
                        userSQL, PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setString(3, hashPassword(password));

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("User ID not generated.");
                        }

                        userId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(profileSQL)) {

                    ps.setInt(1, userId);
                    ps.setString(2, matricNo);
                    ps.setString(3, course);
                    ps.setString(4, skills);
                    ps.setString(5, interests);

                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Student registration failed: " + e.getMessage());
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 4. REGISTER EMPLOYER
    // =====================================

    public boolean registerEmployer(
            String fullName,
            String email,
            String password,
            String companyName,
            String companyAddress,
            String phoneNumber) {

        String userSQL =
            "INSERT INTO users (full_name, email, password, role, is_active) "
            + "VALUES (?, ?, ?, 'EMPLOYER', TRUE)";

        String profileSQL =
            "INSERT INTO employer_profiles "
            + "(user_id, company_name, company_address, phone_number, is_verified) "
            + "VALUES (?, ?, ?, ?, FALSE)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement ps = conn.prepareStatement(
                        userSQL, PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setString(3, hashPassword(password));

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("User ID not generated.");
                        }

                        userId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(profileSQL)) {

                    ps.setInt(1, userId);
                    ps.setString(2, companyName);
                    ps.setString(3, companyAddress);
                    ps.setString(4, phoneNumber);

                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Employer registration failed: " + e.getMessage());
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 5. LOGIN / AUTHENTICATION
    // =====================================

    public User login(String email, String password) {

        String sql =
            "SELECT user_id, full_name, email, password, role, is_active "
            + "FROM users WHERE email = ? AND is_active = TRUE";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String storedPassword = rs.getString("password");

                        if (!verifyPassword(password, storedPassword)) {
                            return null;
                        }

                        int userId = rs.getInt("user_id");
                        String name = rs.getString("full_name");
                        String userEmail = rs.getString("email");
                        String role = rs.getString("role");
                        boolean active = rs.getBoolean("is_active");

                        return new User(
                            userId,
                            name,
                            userEmail,
                            storedPassword,
                            role,
                            active
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return null;
    }


    // =====================================
    // 6. GET USER BY ID
    // =====================================

    public User getUserById(int userId) {

        String sql =
            "SELECT user_id, full_name, email, password, role, is_active "
            + "FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String role = rs.getString("role");

                        return new User(
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            role,
                            rs.getBoolean("is_active")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get user error: " + e.getMessage());
        }

        return null;
    }


    // =====================================
    // 7. SOFT DELETE / DEACTIVATE ACCOUNT
    // =====================================

    public boolean deactivateUser(int userId) {

        String sql =
            "UPDATE users SET is_active = FALSE WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, userId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Deactivate user error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 8. REACTIVATE ACCOUNT
    // =====================================

    public boolean reactivateUser(int userId) {

        String sql =
            "UPDATE users SET is_active = TRUE WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, userId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Reactivate user error: " + e.getMessage());
            return false;
        }
    }

public boolean createAdmin(String fullName, String email, String password) {

    String sql = "INSERT INTO users "
            + "(full_name, email, password, role, is_active) "
            + "VALUES (?, ?, ?, 'ADMIN', TRUE)";

    try (Connection conn = DBConnection.getConnection()) {

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, hashPassword(password));

            return ps.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        System.out.println("Admin creation failed: " + e.getMessage());
        return false;
    }
}


}
