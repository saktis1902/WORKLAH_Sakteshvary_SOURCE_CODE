
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;

import java.util.ArrayList;
import java.util.List;

import model.StudentAvailability;

public class AvailabilityDAO {

    // =====================================
    // 1. ADD STUDENT AVAILABILITY
    // =====================================

    public boolean addAvailability(StudentAvailability availability) {

        String sql = "INSERT INTO student_availability "
                + "(student_id, available_day, start_time, end_time) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, availability.getStudentId());
                ps.setString(2, availability.getAvailableDay());
                ps.setTime(3, availability.getStartTime());
                ps.setTime(4, availability.getEndTime());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Add availability error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 2. GET AVAILABILITY BY STUDENT ID
    // =====================================

    public List<StudentAvailability> getAvailabilityByStudent(int studentId) {

        List<StudentAvailability> availabilityList = new ArrayList<>();

        String sql = "SELECT * FROM student_availability "
                + "WHERE student_id = ? "
                + "ORDER BY FIELD(available_day, "
                + "'Monday', 'Tuesday', 'Wednesday', 'Thursday', "
                + "'Friday', 'Saturday', 'Sunday')";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return availabilityList;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        StudentAvailability availability =
                                mapAvailability(rs);

                        availabilityList.add(availability);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Get availability error: " + e.getMessage());
        }

        return availabilityList;
    }


    // =====================================
    // 3. UPDATE AVAILABILITY
    // =====================================

    public boolean updateAvailability(StudentAvailability availability) {

        String sql = "UPDATE student_availability SET "
                + "available_day = ?, "
                + "start_time = ?, "
                + "end_time = ? "
                + "WHERE availability_id = ? "
                + "AND student_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, availability.getAvailableDay());
                ps.setTime(2, availability.getStartTime());
                ps.setTime(3, availability.getEndTime());
                ps.setInt(4, availability.getAvailabilityId());
                ps.setInt(5, availability.getStudentId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Update availability error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 4. DELETE AVAILABILITY
    // =====================================

    public boolean deleteAvailability(int availabilityId, int studentId) {

        String sql = "DELETE FROM student_availability "
                + "WHERE availability_id = ? AND student_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, availabilityId);
                ps.setInt(2, studentId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Delete availability error: " + e.getMessage());
            return false;
        }
    }


    // =====================================
    // 5. CONVERT RESULTSET INTO OBJECT
    // =====================================

    private StudentAvailability mapAvailability(ResultSet rs)
            throws SQLException {

        StudentAvailability availability = new StudentAvailability();

        availability.setAvailabilityId(
                rs.getInt("availability_id"));

        availability.setStudentId(
                rs.getInt("student_id"));

        availability.setAvailableDay(
                rs.getString("available_day"));

        availability.setStartTime(
                rs.getTime("start_time"));

        availability.setEndTime(
                rs.getTime("end_time"));

        return availability;
    }

}
