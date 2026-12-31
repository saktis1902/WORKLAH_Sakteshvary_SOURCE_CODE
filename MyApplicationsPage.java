
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import database.DBConnection;
import model.User;

public class MyApplicationsPage extends JFrame {

    private User user;
    private JTable applicationTable;
    private DefaultTableModel tableModel;

    public MyApplicationsPage(User user) {
        this.user = user;

        setTitle("WORKLAH! - My Applications");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("My Applications");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(30, 60, 120));

        String[] columns = {
            "Application ID", "Job Title", "Company",
            "Location", "Hourly Rate (RM)", "Applied Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        applicationTable = new JTable(tableModel);
        applicationTable.setRowHeight(30);
        applicationTable.setFont(new Font("Arial", Font.PLAIN, 12));
        applicationTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(applicationTable);

        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        refreshButton.setBackground(new Color(40, 100, 180));
        refreshButton.setForeground(Color.WHITE);

        closeButton.setBackground(Color.GRAY);
        closeButton.setForeground(Color.WHITE);

        refreshButton.setFocusPainted(false);
        closeButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadApplications());
        closeButton.addActionListener(e -> dispose());

        loadApplications();
    }

    private void loadApplications() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT a.application_id, j.job_title, ep.company_name, " +
            "j.location, j.hourly_rate, a.applied_date, a.status " +
            "FROM applications a " +
            "JOIN student_profiles sp ON a.student_id = sp.student_id " +
            "JOIN jobs j ON a.job_id = j.job_id " +
            "JOIN employer_profiles ep ON j.employer_id = ep.employer_id " +
            "WHERE sp.user_id = ? " +
            "ORDER BY a.applied_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] row = {
                        rs.getInt("application_id"),
                        rs.getString("job_title"),
                        rs.getString("company_name"),
                        rs.getString("location"),
                        rs.getDouble("hourly_rate"),
                        rs.getTimestamp("applied_date"),
                        rs.getString("status")
                    };

                    tableModel.addRow(row);
                }
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "You have not applied for any jobs yet."
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load applications: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}
