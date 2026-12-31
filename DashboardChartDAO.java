
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardChartDAO {

    // APPLICATION COUNT BY STATUS
    public int getApplicationCount(String status) {

        String sql = "SELECT COUNT(*) FROM applications WHERE status = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            System.out.println("Application count error: " + e.getMessage());
        }

        return 0;
    }

    // TOTAL APPROVED JOBS
    public int getTotalApprovedJobs() {

        String sql = "SELECT COUNT(*) FROM jobs "
                   + "WHERE is_active = TRUE "
                   + "AND approval_status = 'APPROVED'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            System.out.println("Approved jobs error: " + e.getMessage());
        }

        return 0;
    }

    // TOTAL PENDING JOBS
    public int getTotalPendingJobs() {

        String sql = "SELECT COUNT(*) FROM jobs "
                   + "WHERE is_active = TRUE "
                   + "AND approval_status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            System.out.println("Pending jobs error: " + e.getMessage());
        }

        return 0;
    }

    // APPROVED JOBS BY CATEGORY
    public Map<String, Integer> getJobsByCategory() {

        Map<String, Integer> categoryData = new LinkedHashMap<>();

        String sql = "SELECT category, COUNT(*) AS total "
                   + "FROM jobs "
                   + "WHERE is_active = TRUE "
                   + "AND approval_status = 'APPROVED' "
                   + "GROUP BY category "
                   + "ORDER BY total DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String category = rs.getString("category");
                int total = rs.getInt("total");

                if (category == null || category.trim().isEmpty()) {
                    category = "Unspecified";
                }

                categoryData.put(category, total);
            }

        } catch (Exception e) {
            System.out.println("Job category error: " + e.getMessage());
        }

        return categoryData;
    }
}
