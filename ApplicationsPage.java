
package view;

import database.DBConnection;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ApplicationsPage extends JFrame {

    private User user;
    private JTable applicationTable;
    private DefaultTableModel tableModel;
    private int employerId;

    public ApplicationsPage(User user) {

        this.user = user;

        setTitle("WORKLAH! - Manage Applications");
        setSize(1050, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        employerId = getEmployerId();

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Manage Applications");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(30, 55, 100));

        JLabel subtitle = new JLabel(
            "View student applications and manage their status."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setBackground(Color.WHITE);
        headingPanel.add(heading);
        headingPanel.add(subtitle);

        mainPanel.add(headingPanel, BorderLayout.NORTH);

        String[] columns = {
            "Application ID",
            "Student Name",
            "Matric Number",
            "Course",
            "Email",
            "Job Title",
            "Applied Date",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        applicationTable = new JTable(tableModel);
        applicationTable.setRowHeight(28);
        applicationTable.setFont(new Font("Arial", Font.PLAIN, 12));
        applicationTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(applicationTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton acceptButton = new JButton("ACCEPT");
        JButton rejectButton = new JButton("REJECT");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        acceptButton.setBackground(new Color(40, 150, 90));
        acceptButton.setForeground(Color.WHITE);

        rejectButton.setBackground(new Color(200, 60, 60));
        rejectButton.setForeground(Color.WHITE);

        refreshButton.setBackground(new Color(45, 90, 160));
        refreshButton.setForeground(Color.WHITE);

        JButton[] buttons = {
            acceptButton, rejectButton, refreshButton, closeButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(130, 38));
        }

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );
        buttonPanel.setBackground(Color.WHITE);

        buttonPanel.add(acceptButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        acceptButton.addActionListener(e -> updateApplicationStatus("ACCEPTED"));
        rejectButton.addActionListener(e -> updateApplicationStatus("REJECTED"));
        refreshButton.addActionListener(e -> loadApplications());
        closeButton.addActionListener(e -> dispose());

        if (employerId == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Employer profile not found. Please check your account."
            );
        } else {
            loadApplications();
        }
    }

    private int getEmployerId() {

        String sql = "SELECT employer_id FROM employer_profiles WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("employer_id");
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error retrieving employer ID: " + e.getMessage()
            );
        }

        return -1;
    }

    private void loadApplications() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT a.application_id, u.full_name, sp.matric_no, " +
            "sp.course, u.email, j.job_title, a.applied_date, a.status " +
            "FROM applications a " +
            "JOIN jobs j ON a.job_id = j.job_id " +
            "JOIN student_profiles sp ON a.student_id = sp.student_id " +
            "JOIN users u ON sp.user_id = u.user_id " +
            "WHERE j.employer_id = ? " +
            "ORDER BY a.applied_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, employerId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] row = {
                        rs.getInt("application_id"),
                        rs.getString("full_name"),
                        rs.getString("matric_no"),
                        rs.getString("course"),
                        rs.getString("email"),
                        rs.getString("job_title"),
                        rs.getTimestamp("applied_date"),
                        rs.getString("status")
                    };

                    tableModel.addRow(row);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load applications: " + e.getMessage()
            );
        }
    }

    private void updateApplicationStatus(String status) {

        int selectedRow = applicationTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an application first."
            );
            return;
        }

        int applicationId = (int) tableModel.getValueAt(
            selectedRow, 0
        );

        String currentStatus = tableModel.getValueAt(
            selectedRow, 7
        ).toString();

        if (currentStatus.equals(status)) {
            JOptionPane.showMessageDialog(
                this,
                "This application is already " + status + "."
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to " + status.toLowerCase()
                + " this application?",
            "Confirm Application Status",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "UPDATE applications a " +
            "JOIN jobs j ON a.job_id = j.job_id " +
            "SET a.status = ? " +
            "WHERE a.application_id = ? AND j.employer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, status);
            pst.setInt(2, applicationId);
            pst.setInt(3, employerId);

            int result = pst.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Application successfully " + status.toLowerCase() + "!"
                );
                loadApplications();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Unable to update application."
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error updating application: " + e.getMessage()
            );
        }
    }
}
