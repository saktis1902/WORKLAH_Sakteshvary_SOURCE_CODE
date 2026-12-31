
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.JobSchedule;

public class JobScheduleDAO {

    // =====================================
    // 1. ADD JOB SCHEDULE
    // =====================================

    public boolean addJobSchedule(JobSchedule schedule) {

        String sql = "INSERT INTO job_schedules "
                + "(job_id, working_day, start_time, end_time) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, schedule.getJobId());
                ps.setString(2, schedule.getWorkingDay());
                ps.setTime(3, schedule.getStartTime());
                ps.setTime(4, schedule.getEndTime());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Add job schedule error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 2. GET SCHEDULES BY JOB ID
    // =====================================

    public List<JobSchedule> getSchedulesByJob(int jobId) {

        List<JobSchedule> scheduleList = new ArrayList<>();

        String sql = "SELECT * FROM job_schedules "
                + "WHERE job_id = ? "
                + "ORDER BY FIELD(working_day, "
                + "'Monday', 'Tuesday', 'Wednesday', 'Thursday', "
                + "'Friday', 'Saturday', 'Sunday')";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return scheduleList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, jobId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        scheduleList.add(mapJobSchedule(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get job schedules error: " + e.getMessage());
        }

        return scheduleList;
    }


    // =====================================
    // 3. UPDATE JOB SCHEDULE
    // =====================================

    public boolean updateJobSchedule(JobSchedule schedule) {

        String sql = "UPDATE job_schedules SET "
                + "working_day = ?, "
                + "start_time = ?, "
                + "end_time = ? "
                + "WHERE schedule_id = ? "
                + "AND job_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, schedule.getWorkingDay());
                ps.setTime(2, schedule.getStartTime());
                ps.setTime(3, schedule.getEndTime());
                ps.setInt(4, schedule.getScheduleId());
                ps.setInt(5, schedule.getJobId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Update job schedule error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 4. DELETE JOB SCHEDULE
    // =====================================

    public boolean deleteJobSchedule(int scheduleId, int jobId) {

        String sql = "DELETE FROM job_schedules "
                + "WHERE schedule_id = ? AND job_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, scheduleId);
                ps.setInt(2, jobId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Delete job schedule error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 5. CONVERT RESULTSET INTO OBJECT
    // =====================================

    private JobSchedule mapJobSchedule(ResultSet rs)
            throws SQLException {

        JobSchedule schedule = new JobSchedule();

        schedule.setScheduleId(rs.getInt("schedule_id"));
        schedule.setJobId(rs.getInt("job_id"));
        schedule.setWorkingDay(rs.getString("working_day"));
        schedule.setStartTime(rs.getTime("start_time"));
        schedule.setEndTime(rs.getTime("end_time"));

        return schedule;
    }

}
