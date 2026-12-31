
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import database.DBConnection;
import model.User;

public class JobApprovalPage extends JFrame {

    private User user;
    private JTable jobTable;
    private DefaultTableModel tableModel;

    public JobApprovalPage(User user) {
        this.user = user;

        setTitle("WORKLAH! - Job Approval");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Approve Job Advertisements");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(30, 60, 120));

        String[] columns = {
            "Job ID", "Company", "Job Title", "Category",
            "Description", "Location", "Hourly Rate"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jobTable = new JTable(tableModel);
        jobTable.setRowHeight(30);
        jobTable.setFont(new Font("Arial", Font.PLAIN, 12));
        jobTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(jobTable);

        JButton approveButton = new JButton("APPROVE JOB");
        JButton rejectButton = new JButton("REJECT JOB");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        approveButton.setBackground(new Color(40, 150, 90));
        approveButton.setForeground(Color.WHITE);

        rejectButton.setBackground(new Color(200, 60, 60));
        rejectButton.setForeground(Color.WHITE);

        refreshButton.setBackground(new Color(40, 100, 180));
        refreshButton.setForeground(Color.WHITE);

        closeButton.setBackground(Color.GRAY);
        closeButton.setForeground(Color.WHITE);

        JButton[] buttons = {
            approveButton, rejectButton, refreshButton, closeButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(140, 38));
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        approveButton.addActionListener(e -> updateJobStatus("APPROVED"));
        rejectButton.addActionListener(e -> updateJobStatus("REJECTED"));
        refreshButton.addActionListener(e -> loadPendingJobs());
        closeButton.addActionListener(e -> dispose());

        loadPendingJobs();
    }

    private void loadPendingJobs() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT j.job_id, ep.company_name, j.job_title, " +
            "j.category, j.job_description, j.location, j.hourly_rate " +
            "FROM jobs j " +
            "JOIN employer_profiles ep ON j.employer_id = ep.employer_id " +
            "WHERE j.approval_status = 'PENDING' " +
            "AND j.is_active = TRUE " +
            "AND ep.is_verified = TRUE " +
            "ORDER BY j.posted_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Object[] row = {
                    rs.getInt("job_id"),
                    rs.getString("company_name"),
                    rs.getString("job_title"),
                    rs.getString("category"),
                    rs.getString("job_description"),
                    rs.getString("location"),
                    rs.getDouble("hourly_rate")
                };

                tableModel.addRow(row);
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "No pending job advertisements found."
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load pending jobs: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }

    private void updateJobStatus(String status) {

        int selectedRow = jobTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a job first."
            );
            return;
        }

        int jobId = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to " + status.toLowerCase()
                + " this job?",
            "Confirm Action",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "UPDATE jobs SET approval_status = ? " +
            "WHERE job_id = ? AND approval_status = 'PENDING' " +
            "AND is_active = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, status);
            pst.setInt(2, jobId);

            int updated = pst.executeUpdate();

            if (updated > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Job " + status.toLowerCase() + " successfully!"
                );
                loadPendingJobs();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Unable to update this job. Please refresh."
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error updating job: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}
