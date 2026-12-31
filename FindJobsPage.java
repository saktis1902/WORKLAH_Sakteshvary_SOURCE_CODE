
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.List;

import model.User;
import model.Job;
import database.DBConnection;
import database.JobDAO;
import database.ApplicationDAO;

public class FindJobsPage extends JFrame {

    private User user;
    private int studentId;

    private JTextField searchField;
    private JTable jobsTable;
    private DefaultTableModel tableModel;

    private JobDAO jobDAO;
    private ApplicationDAO applicationDAO;

    public FindJobsPage(User user) {

        this.user = user;

        jobDAO = new JobDAO();
        applicationDAO = new ApplicationDAO();

        studentId = getStudentId();

        setTitle("WORKLAH! - Find Jobs");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 248, 253));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // PAGE TITLE
        JLabel title = new JLabel("Find Part-Time Jobs");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(24, 45, 85));

        JLabel subtitle = new JLabel(
                "Explore available part-time opportunities."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setBackground(new Color(245, 248, 253));

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(subtitle);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(new Color(245, 248, 253));

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton searchButton = new JButton("SEARCH");
        JButton refreshButton = new JButton("REFRESH");

        searchButton.setBackground(new Color(45, 105, 190));
        searchButton.setForeground(Color.WHITE);

        refreshButton.setBackground(new Color(24, 45, 85));
        refreshButton.setForeground(Color.WHITE);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchPanel.add(refreshButton, BorderLayout.WEST);

        // JOB TABLE
        String[] columns = {
                "Job ID",
                "Job Title",
                "Category",
                "Location",
                "Hourly Rate (RM)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jobsTable = new JTable(tableModel);
        jobsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        jobsTable.setRowHeight(30);
        jobsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        jobsTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(jobsTable);

        // BOTTOM BUTTONS
        JButton detailsButton = new JButton("VIEW DETAILS");
        JButton applyButton = new JButton("APPLY FOR JOB");
        JButton backButton = new JButton("BACK TO DASHBOARD");

        detailsButton.setBackground(new Color(45, 105, 190));
        applyButton.setBackground(new Color(30, 140, 90));
        backButton.setBackground(new Color(24, 45, 85));

        detailsButton.setForeground(Color.WHITE);
        applyButton.setForeground(Color.WHITE);
        backButton.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setBackground(new Color(245, 248, 253));

        buttonPanel.add(backButton);
        buttonPanel.add(detailsButton);
        buttonPanel.add(applyButton);

        // TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout(15, 15));
        topPanel.setBackground(new Color(245, 248, 253));

        topPanel.add(headingPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // LOAD ALL JOBS
        loadJobs();

        // SEARCH BUTTON
        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                loadJobs();
            } else {
                searchJobs(keyword);
            }
        });

        // SEARCH WHEN ENTER IS PRESSED
        searchField.addActionListener(e -> searchButton.doClick());

        // REFRESH BUTTON
        refreshButton.addActionListener(e -> {

            searchField.setText("");
            loadJobs();

        });

        // VIEW DETAILS BUTTON
        detailsButton.addActionListener(e -> viewJobDetails());

        // APPLY BUTTON
        applyButton.addActionListener(e -> applyForJob());

        // BACK BUTTON
        backButton.addActionListener(e -> dispose());

    }

    // GET STUDENT ID USING USER ID
    private int getStudentId() {

        String sql = "SELECT student_id FROM student_profiles WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("student_id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // LOAD ALL AVAILABLE JOBS
    private void loadJobs() {

        tableModel.setRowCount(0);

        List<Job> jobs = jobDAO.getAllJobs();

        displayJobs(jobs);
    }

    // SEARCH JOBS
    private void searchJobs(String keyword) {

        tableModel.setRowCount(0);

        List<Job> jobs = jobDAO.searchJobs(keyword);

        displayJobs(jobs);
    }

    // DISPLAY JOBS IN TABLE
    private void displayJobs(List<Job> jobs) {

        tableModel.setRowCount(0);

        for (Job job : jobs) {

            Object[] row = {
                    job.getJobId(),
                    job.getJobTitle(),
                    job.getCategory(),
                    job.getLocation(),
                    String.format("%.2f", job.getHourlyRate())
            };

            tableModel.addRow(row);
        }

        if (jobs.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No jobs found.",
                    "Job Search",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // GET SELECTED JOB
    private Job getSelectedJob() {

        int selectedRow = jobsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a job first."
            );

            return null;
        }

        int jobId = (int) tableModel.getValueAt(
                selectedRow, 0
        );

        return jobDAO.getJobById(jobId);
    }

    // VIEW JOB DETAILS
    private void viewJobDetails() {

        Job job = getSelectedJob();

        if (job == null) {
            return;
        }

        String details =
                "Job Title: " + job.getJobTitle()
                + "\nCategory: " + job.getCategory()
                + "\nLocation: " + job.getLocation()
                + "\nHourly Rate: RM " + job.getHourlyRate()
                + "\nHours Per Day: " + job.getHoursPerDay()
                + "\nDays Per Week: " + job.getDaysPerWeek()
                + "\n\nJob Description:\n"
                + job.getJobDescription()
                + "\n\nRequired Skills:\n"
                + job.getRequiredSkills()
                + "\n\nRequired Interests:\n"
                + job.getRequiredInterests();

        JOptionPane.showMessageDialog(
                this,
                details,
                "Job Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // APPLY FOR JOB
    private void applyForJob() {

        Job job = getSelectedJob();

        if (job == null) {
            return;
        }

        if (studentId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Student profile not found. Please contact the administrator."
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Do you want to apply for " + job.getJobTitle() + "?",
                "Confirm Application",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            boolean success = applicationDAO.applyForJob(
                    studentId,
                    job.getJobId()
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Application submitted successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Application failed. You may have already applied for this job, or the job is no longer available.",
                        "Application Failed",
                        JOptionPane.WARNING_MESSAGE
                );

            }
        }
    }
}
