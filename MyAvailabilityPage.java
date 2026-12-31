
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import database.DBConnection;
import model.User;

public class MyAvailabilityPage extends JFrame {

    private User user;
    private JTable availabilityTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> dayBox;
    private JTextField startField;
    private JTextField endField;

    private int studentId;

    public MyAvailabilityPage(User user) {
        this.user = user;

        setTitle("WORKLAH! - My Availability");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Manage My Availability");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(30, 60, 120));

        JPanel inputPanel = new JPanel(new GridLayout(2, 3, 10, 8));
        inputPanel.setBackground(Color.WHITE);

        dayBox = new JComboBox<>(new String[]{
            "Monday", "Tuesday", "Wednesday", "Thursday",
            "Friday", "Saturday", "Sunday"
        });

        startField = new JTextField("09:00");
        endField = new JTextField("17:00");

        inputPanel.add(new JLabel("Available Day"));
        inputPanel.add(new JLabel("Start Time (HH:mm)"));
        inputPanel.add(new JLabel("End Time (HH:mm)"));

        inputPanel.add(dayBox);
        inputPanel.add(startField);
        inputPanel.add(endField);

        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        String[] columns = {
            "Availability ID", "Day", "Start Time", "End Time"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        availabilityTable = new JTable(tableModel);
        availabilityTable.setRowHeight(28);

        JScrollPane scrollPane = new JScrollPane(availabilityTable);

        JButton addButton = new JButton("ADD");
        JButton updateButton = new JButton("UPDATE");
        JButton deleteButton = new JButton("DELETE");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        JButton[] buttons = {
            addButton, updateButton, deleteButton,
            refreshButton, closeButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(120, 35));
        }

        addButton.setBackground(new Color(40, 150, 90));
        addButton.setForeground(Color.WHITE);

        updateButton.setBackground(new Color(40, 100, 180));
        updateButton.setForeground(Color.WHITE);

        deleteButton.setBackground(new Color(200, 60, 60));
        deleteButton.setForeground(Color.WHITE);

        refreshButton.setBackground(new Color(100, 100, 100));
        refreshButton.setForeground(Color.WHITE);

        closeButton.setBackground(Color.GRAY);
        closeButton.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        addButton.addActionListener(e -> addAvailability());
        updateButton.addActionListener(e -> updateAvailability());
        deleteButton.addActionListener(e -> deleteAvailability());
        refreshButton.addActionListener(e -> loadAvailability());
        closeButton.addActionListener(e -> dispose());

        availabilityTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFields();
            }
        });

        findStudentId();
        loadAvailability();
    }

    private void findStudentId() {

        String sql =
            "SELECT student_id FROM student_profiles WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    studentId = rs.getInt("student_id");
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Student profile not found."
                    );
                    dispose();
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error finding student profile: " + e.getMessage()
            );
        }
    }

    private void loadAvailability() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT availability_id, available_day, start_time, end_time " +
            "FROM student_availability " +
            "WHERE student_id = ? ORDER BY availability_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, studentId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {

                    Object[] row = {
                        rs.getInt("availability_id"),
                        rs.getString("available_day"),
                        rs.getTime("start_time"),
                        rs.getTime("end_time")
                    };

                    tableModel.addRow(row);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load availability: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }

    private Time getTime(String value) {

        if (!value.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException(
                "Enter time in HH:mm format, for example 09:00."
            );
        }

        return Time.valueOf(value + ":00");
    }

    private void addAvailability() {

        try {
            String day = (String) dayBox.getSelectedItem();
            Time start = getTime(startField.getText().trim());
            Time end = getTime(endField.getText().trim());

            if (!start.before(end)) {
                JOptionPane.showMessageDialog(
                    this,
                    "End time must be later than start time."
                );
                return;
            }

            String sql =
                "INSERT INTO student_availability " +
                "(student_id, available_day, start_time, end_time) " +
                "VALUES (?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, studentId);
                pst.setString(2, day);
                pst.setTime(3, start);
                pst.setTime(4, end);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Availability added successfully!"
                );

                loadAvailability();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error adding availability: " + e.getMessage()
            );
        }
    }

    private void fillFields() {

        int row = availabilityTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        dayBox.setSelectedItem(tableModel.getValueAt(row, 1));

        startField.setText(
            tableModel.getValueAt(row, 2).toString().substring(0, 5)
        );

        endField.setText(
            tableModel.getValueAt(row, 3).toString().substring(0, 5)
        );
    }

    private void updateAvailability() {

        int row = availabilityTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an availability record."
            );
            return;
        }

        try {
            int availabilityId =
                (int) tableModel.getValueAt(row, 0);

            Time start = getTime(startField.getText().trim());
            Time end = getTime(endField.getText().trim());

            if (!start.before(end)) {
                JOptionPane.showMessageDialog(
                    this,
                    "End time must be later than start time."
                );
                return;
            }

            String sql =
                "UPDATE student_availability " +
                "SET available_day = ?, start_time = ?, end_time = ? " +
                "WHERE availability_id = ? AND student_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, (String) dayBox.getSelectedItem());
                pst.setTime(2, start);
                pst.setTime(3, end);
                pst.setInt(4, availabilityId);
                pst.setInt(5, studentId);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Availability updated successfully!"
                );

                loadAvailability();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error updating availability: " + e.getMessage()
            );
        }
    }

    private void deleteAvailability() {

        int row = availabilityTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an availability record."
            );
            return;
        }

        int availabilityId =
            (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this availability?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM student_availability " +
            "WHERE availability_id = ? AND student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, availabilityId);
            pst.setInt(2, studentId);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Availability deleted successfully!"
            );

            loadAvailability();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error deleting availability: " + e.getMessage()
            );
        }
    }
}
