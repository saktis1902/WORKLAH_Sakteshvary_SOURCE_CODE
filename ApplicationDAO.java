
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

import model.Application;

public class ApplicationDAO {

    // =====================================
    // 1. APPLY FOR A JOB
    // =====================================

    public boolean applyForJob(int studentId, int jobId) {

        String sql = "INSERT INTO applications "
                + "(student_id, job_id, status, applied_date) "
                + "SELECT ?, ?, 'PENDING', CURRENT_TIMESTAMP "
                + "FROM jobs "
                + "WHERE job_id = ? "
                + "AND is_active = TRUE "
                + "AND approval_status = 'APPROVED'";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, jobId);
                ps.setInt(3, jobId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Apply for job error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 2. VIEW STUDENT APPLICATIONS
    // =====================================

    public List<Application> getApplicationsByStudent(int studentId) {

        List<Application> applicationList = new ArrayList<>();

        String sql = "SELECT * FROM applications "
                + "WHERE student_id = ? "
                + "ORDER BY applied_date DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return applicationList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        applicationList.add(mapApplication(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get student applications error: "
                    + e.getMessage());
        }

        return applicationList;
    }


    // =====================================
    // 3. VIEW EMPLOYER APPLICATIONS
    // =====================================

    public List<Application> getApplicationsByEmployer(int employerId) {

        List<Application> applicationList = new ArrayList<>();

        String sql = "SELECT a.* FROM applications a "
                + "INNER JOIN jobs j ON a.job_id = j.job_id "
                + "WHERE j.employer_id = ? "
                + "ORDER BY a.applied_date DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return applicationList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, employerId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        applicationList.add(mapApplication(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get employer applications error: "
                    + e.getMessage());
        }

        return applicationList;
    }


    // =====================================
    // 4. UPDATE APPLICATION STATUS
    // =====================================

    public boolean updateApplicationStatus(
            int applicationId, int employerId, String status) {

        if (!status.equals("ACCEPTED")
                && !status.equals("REJECTED")
                && !status.equals("PENDING")) {
            return false;
        }

        String sql = "UPDATE applications a "
                + "INNER JOIN jobs j ON a.job_id = j.job_id "
                + "SET a.status = ? "
                + "WHERE a.application_id = ? "
                + "AND j.employer_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, applicationId);
                ps.setInt(3, employerId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Update application status error: "
                    + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 5. GET APPLICATION BY ID
    // =====================================

    public Application getApplicationById(int applicationId) {

        String sql = "SELECT * FROM applications "
                + "WHERE application_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, applicationId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return mapApplication(rs);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get application error: " + e.getMessage());
        }

        return null;
    }


    // =====================================
    // 6. CONVERT RESULTSET INTO APPLICATION
    // =====================================

    private Application mapApplication(ResultSet rs)
            throws SQLException {

        Application application = new Application();

        application.setApplicationId(rs.getInt("application_id"));
        application.setStudentId(rs.getInt("student_id"));
        application.setJobId(rs.getInt("job_id"));
        application.setStatus(rs.getString("status"));

        Timestamp appliedDate = rs.getTimestamp("applied_date");
        application.setAppliedDate(appliedDate);

        return application;
    }

}
