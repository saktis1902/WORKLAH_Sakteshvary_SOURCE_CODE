
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDAO {

    // =====================================
    // 1. VERIFY OR REJECT EMPLOYER
    // =====================================

    public boolean verifyEmployer(int employerId, boolean verified) {

        String sql = "UPDATE employer_profiles "
                + "SET is_verified = ? "
                + "WHERE employer_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setBoolean(1, verified);
                ps.setInt(2, employerId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Employer verification error: "
                    + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 2. APPROVE OR REJECT JOB
    // =====================================

    public boolean updateJobApprovalStatus(int jobId, String status) {

        if (!status.equals("APPROVED")
                && !status.equals("REJECTED")
                && !status.equals("PENDING")) {
            return false;
        }

        String sql = "UPDATE jobs "
                + "SET approval_status = ? "
                + "WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, jobId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Job approval error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 3. GET PENDING EMPLOYERS
    // =====================================

    public List<Map<String, Object>> getPendingEmployers() {

        List<Map<String, Object>> employerList = new ArrayList<>();

        String sql = "SELECT ep.employer_id, ep.user_id, "
                + "ep.company_name, ep.company_address, "
                + "ep.phone_number, u.full_name, u.email "
                + "FROM employer_profiles ep "
                + "INNER JOIN users u ON ep.user_id = u.user_id "
                + "WHERE ep.is_verified = FALSE "
                + "AND u.is_active = TRUE";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return employerList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> employer = new HashMap<>();

                    employer.put("employerId",
                            rs.getInt("employer_id"));

                    employer.put("userId",
                            rs.getInt("user_id"));

                    employer.put("companyName",
                            rs.getString("company_name"));

                    employer.put("companyAddress",
                            rs.getString("company_address"));

                    employer.put("phoneNumber",
                            rs.getString("phone_number"));

                    employer.put("fullName",
                            rs.getString("full_name"));

                    employer.put("email",
                            rs.getString("email"));

                    employerList.add(employer);
                }
            }

        } catch (SQLException e) {
            System.out.println("Get pending employers error: "
                    + e.getMessage());
        }

        return employerList;
    }


    // =====================================
    // 4. GET PENDING JOBS
    // =====================================

    public List<Map<String, Object>> getPendingJobs() {

        List<Map<String, Object>> jobList = new ArrayList<>();

        String sql = "SELECT j.job_id, j.employer_id, "
                + "j.job_title, j.category, j.job_description, "
                + "j.location, j.hourly_rate, ep.company_name "
                + "FROM jobs j "
                + "INNER JOIN employer_profiles ep "
                + "ON j.employer_id = ep.employer_id "
                + "WHERE j.approval_status = 'PENDING' "
                + "AND j.is_active = TRUE";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return jobList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> job = new HashMap<>();

                    job.put("jobId", rs.getInt("job_id"));
                    job.put("employerId", rs.getInt("employer_id"));
                    job.put("jobTitle", rs.getString("job_title"));
                    job.put("category", rs.getString("category"));
                    job.put("description", rs.getString("job_description"));
                    job.put("location", rs.getString("location"));
                    job.put("hourlyRate", rs.getDouble("hourly_rate"));
                    job.put("companyName", rs.getString("company_name"));

                    jobList.add(job);
                }
            }

        } catch (SQLException e) {
            System.out.println("Get pending jobs error: " + e.getMessage());
        }

        return jobList;
    }


    // =====================================
    // 5. COUNT PENDING EMPLOYERS
    // =====================================

    public int getPendingEmployerCount() {

        String sql = "SELECT COUNT(*) FROM employer_profiles ep "
                + "INNER JOIN users u ON ep.user_id = u.user_id "
                + "WHERE ep.is_verified = FALSE "
                + "AND u.is_active = TRUE";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return 0;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Pending employer count error: "
                    + e.getMessage());
        }

        return 0;
    }


    // =====================================
    // 6. COUNT PENDING JOBS
    // =====================================

    public int getPendingJobCount() {

        String sql = "SELECT COUNT(*) FROM jobs "
                + "WHERE approval_status = 'PENDING' "
                + "AND is_active = TRUE";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return 0;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Pending job count error: "
                    + e.getMessage());
        }

        return 0;
    }

}
