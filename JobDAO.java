
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.Job;

public class JobDAO {

    // =====================================
    // 1. ADD NEW JOB
    // =====================================

    public boolean addJob(Job job) {

        String sql = "INSERT INTO jobs "
                + "(employer_id, job_title, category, job_description, "
                + "location, hourly_rate, hours_per_day, days_per_week, "
                + "required_skills, required_interests, is_active, approval_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, 'PENDING')";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, job.getEmployerId());
                ps.setString(2, job.getJobTitle());
                ps.setString(3, job.getCategory());
                ps.setString(4, job.getJobDescription());
                ps.setString(5, job.getLocation());
                ps.setDouble(6, job.getHourlyRate());
                ps.setDouble(7, job.getHoursPerDay());
                ps.setInt(8, job.getDaysPerWeek());
                ps.setString(9, job.getRequiredSkills());
                ps.setString(10, job.getRequiredInterests());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Add job error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 2. GET ALL APPROVED JOBS
    // =====================================

    public List<Job> getAllJobs() {

        List<Job> jobList = new ArrayList<>();

        String sql = "SELECT * FROM jobs "
                + "WHERE is_active = TRUE "
                + "AND approval_status = 'APPROVED' "
                + "ORDER BY posted_date DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return jobList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    jobList.add(mapJob(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Get jobs error: " + e.getMessage());
        }

        return jobList;
    }


    // =====================================
    // 3. SEARCH JOBS
    // =====================================

    public List<Job> searchJobs(String keyword) {

        List<Job> jobList = new ArrayList<>();

        String sql = "SELECT * FROM jobs "
                + "WHERE is_active = TRUE "
                + "AND approval_status = 'APPROVED' "
                + "AND (job_title LIKE ? OR category LIKE ? "
                + "OR location LIKE ?) "
                + "ORDER BY posted_date DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return jobList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                String searchValue = "%" + keyword + "%";

                ps.setString(1, searchValue);
                ps.setString(2, searchValue);
                ps.setString(3, searchValue);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        jobList.add(mapJob(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Search jobs error: " + e.getMessage());
        }

        return jobList;
    }


    // =====================================
    // 4. UPDATE JOB
    // =====================================

    public boolean updateJob(Job job) {

        String sql = "UPDATE jobs SET "
                + "job_title = ?, "
                + "category = ?, "
                + "job_description = ?, "
                + "location = ?, "
                + "hourly_rate = ?, "
                + "hours_per_day = ?, "
                + "days_per_week = ?, "
                + "required_skills = ?, "
                + "required_interests = ?, "
                + "approval_status = 'PENDING' "
                + "WHERE job_id = ? AND employer_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, job.getJobTitle());
                ps.setString(2, job.getCategory());
                ps.setString(3, job.getJobDescription());
                ps.setString(4, job.getLocation());
                ps.setDouble(5, job.getHourlyRate());
                ps.setDouble(6, job.getHoursPerDay());
                ps.setInt(7, job.getDaysPerWeek());
                ps.setString(8, job.getRequiredSkills());
                ps.setString(9, job.getRequiredInterests());
                ps.setInt(10, job.getJobId());
                ps.setInt(11, job.getEmployerId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Update job error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 5. SOFT DELETE JOB
    // =====================================

    public boolean deactivateJob(int jobId) {

        String sql = "UPDATE jobs SET is_active = FALSE "
                + "WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, jobId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Deactivate job error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 6. GET JOB BY ID
    // =====================================

    public Job getJobById(int jobId) {

        String sql = "SELECT * FROM jobs "
                + "WHERE job_id = ? "
                + "AND is_active = TRUE "
                + "AND approval_status = 'APPROVED'";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, jobId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return mapJob(rs);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get job error: " + e.getMessage());
        }

        return null;
    }


    // =====================================
    // 7. CONVERT RESULTSET INTO JOB OBJECT
    // =====================================

    private Job mapJob(ResultSet rs) throws SQLException {

        Job job = new Job();

        job.setJobId(rs.getInt("job_id"));
        job.setEmployerId(rs.getInt("employer_id"));
        job.setJobTitle(rs.getString("job_title"));
        job.setCategory(rs.getString("category"));
        job.setJobDescription(rs.getString("job_description"));
        job.setLocation(rs.getString("location"));
        job.setHourlyRate(rs.getDouble("hourly_rate"));
        job.setHoursPerDay(rs.getDouble("hours_per_day"));
        job.setDaysPerWeek(rs.getInt("days_per_week"));
        job.setRequiredSkills(rs.getString("required_skills"));
        job.setRequiredInterests(rs.getString("required_interests"));
        job.setActive(rs.getBoolean("is_active"));
        job.setApprovalStatus(rs.getString("approval_status"));

        return job;
    }

}
