
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import database.DBConnection;
import model.User;

public class EmployerVerificationPage extends JFrame {

    private User user;
    private JTable employerTable;
    private DefaultTableModel tableModel;

    public EmployerVerificationPage(User user) {

        this.user = user;

        setTitle("WORKLAH! - Employer Verification");
        setSize(1000, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // HEADING
        JLabel heading = new JLabel("Employer Verification");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(24, 45, 85));

        JLabel subtitle = new JLabel(
                "Review and verify employer registrations."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setBackground(Color.WHITE);
        headingPanel.add(heading);
        headingPanel.add(subtitle);

        mainPanel.add(headingPanel, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "Employer ID",
            "Company Name",
            "Owner Name",
            "Email",
            "Address",
            "Phone Number"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employerTable = new JTable(tableModel);
        employerTable.setRowHeight(28);
        employerTable.setFont(new Font("Arial", Font.PLAIN, 12));
        employerTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(employerTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // BUTTONS
        JButton verifyButton = new JButton("VERIFY EMPLOYER");
        JButton rejectButton = new JButton("REJECT EMPLOYER");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        styleButton(verifyButton, new Color(40, 150, 90));
        styleButton(rejectButton, new Color(200, 60, 60));
        styleButton(refreshButton, new Color(45, 105, 190));
        styleButton(closeButton, new Color(100, 100, 100));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setBackground(Color.WHITE);

        buttonPanel.add(verifyButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // BUTTON ACTIONS
        verifyButton.addActionListener(e -> updateVerification(true));

        rejectButton.addActionListener(e -> updateVerification(false));

        refreshButton.addActionListener(e -> loadEmployers());

        closeButton.addActionListener(e -> dispose());

        loadEmployers();
    }

    // LOAD PENDING EMPLOYERS
    private void loadEmployers() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT ep.employer_id, ep.company_name, " +
                "u.full_name, u.email, ep.company_address, ep.phone_number " +
                "FROM employer_profiles ep " +
                "JOIN users u ON ep.user_id = u.user_id " +
                "WHERE ep.is_verified = FALSE " +
                "AND u.is_active = TRUE " +
                "ORDER BY ep.employer_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Object[] row = {
                    rs.getInt("employer_id"),
                    rs.getString("company_name"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("company_address"),
                    rs.getString("phone_number")
                };

                tableModel.addRow(row);
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "There are no pending employer registrations."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading employers: " + e.getMessage()
            );
        }
    }

    // VERIFY OR REJECT EMPLOYER
    private void updateVerification(boolean verified) {

        int selectedRow = employerTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employer first."
            );

            return;
        }

        int employerId = (int) tableModel.getValueAt(
                selectedRow, 0
        );

        String companyName = tableModel.getValueAt(
                selectedRow, 1
        ).toString();

        String action = verified ? "verify" : "reject";

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + action +
                " " + companyName + "?",
                "Confirm Action",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        if (verified) {

            String sql =
                    "UPDATE employer_profiles SET is_verified = TRUE " +
                    "WHERE employer_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, employerId);

                int result = pst.executeUpdate();

                if (result > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Employer verified successfully!"
                    );

                    loadEmployers();

                }

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error verifying employer: " + e.getMessage()
                );
            }

        } else {

            // REJECT: DEACTIVATE EMPLOYER ACCOUNT
            String sql =
                    "UPDATE users u " +
                    "JOIN employer_profiles ep ON u.user_id = ep.user_id " +
                    "SET u.is_active = FALSE " +
                    "WHERE ep.employer_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, employerId);

                int result = pst.executeUpdate();

                if (result > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Employer registration rejected."
                    );

                    loadEmployers();
                }

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error rejecting employer: " + e.getMessage()
                );
            }
        }
    }

    // STYLE BUTTONS
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
