
package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import database.DBConnection;
import database.JobDAO;
import model.Job;
import model.User;

public class ManageJobsPage extends JFrame {

    private User user;
    private JobDAO jobDAO;

    private JTable jobsTable;
    private DefaultTableModel tableModel;

    private List<Job> jobs = new ArrayList<>();
    private int employerId;

    private final Color NAVY = new Color(24, 45, 85);
    private final Color BLUE = new Color(35, 105, 190);

    private final String[] SKILLS = {
        "Communication", "Microsoft Excel", "Microsoft Word",
        "Canva", "Programming", "Customer Service",
        "Teamwork", "Problem Solving", "Time Management",
        "Graphic Design"
    };

    private final String[] INTERESTS = {
        "Administration", "Retail", "Food & Beverage",
        "Education", "Technology", "Customer Service",
        "Marketing", "Event Management", "Data Entry", "Design"
    };

    private final String[] DAYS = {
        "Monday", "Tuesday", "Wednesday", "Thursday",
        "Friday", "Saturday", "Sunday"
    };

    public ManageJobsPage(User user) {

        this.user = user;
        this.jobDAO = new JobDAO();

        setTitle("WORKLAH! - Manage Jobs");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        employerId = getEmployerId();

        createInterface();
        loadJobs();
    }

    private int getEmployerId() {

        String sql =
            "SELECT employer_id FROM employer_profiles WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, user.getUserId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("employer_id");
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return -1;
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 248, 253));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 248, 253));

        JLabel heading = new JLabel("Manage Job Listings");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
            "View, edit and manage your job advertisements."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );
        titlePanel.setBackground(new Color(245, 248, 253));
        titlePanel.add(heading);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {
            "Job ID", "Job Title", "Category",
            "Location", "Hourly Rate (RM)", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jobsTable = new JTable(tableModel);
        jobsTable.setRowHeight(30);
        jobsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        jobsTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        mainPanel.add(new JScrollPane(jobsTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setBackground(new Color(245, 248, 253));

        JButton refreshButton = new JButton("REFRESH");
        JButton editButton = new JButton("EDIT JOB");
        JButton deactivateButton = new JButton("DEACTIVATE JOB");
        JButton closeButton = new JButton("CLOSE");

        styleButton(refreshButton, new Color(80, 100, 130));
        styleButton(editButton, BLUE);
        styleButton(deactivateButton, new Color(190, 55, 55));
        styleButton(closeButton, new Color(90, 90, 90));

        refreshButton.addActionListener(e -> loadJobs());
        editButton.addActionListener(e -> editJob());
        deactivateButton.addActionListener(e -> deactivateJob());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deactivateButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadJobs() {

        tableModel.setRowCount(0);
        jobs.clear();

        if (employerId == -1) {
            JOptionPane.showMessageDialog(
                this, "Employer profile not found."
            );
            return;
        }

        String sql = "SELECT * FROM jobs "
                   + "WHERE employer_id = ? AND is_active = TRUE "
                   + "ORDER BY posted_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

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

                    jobs.add(job);

                    tableModel.addRow(new Object[]{
                        job.getJobId(),
                        job.getJobTitle(),
                        job.getCategory(),
                        job.getLocation(),
                        String.format("%.2f", job.getHourlyRate()),
                        job.getApprovalStatus()
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Unable to load jobs: " + e.getMessage()
            );
        }
    }

    private Job getSelectedJob() {

        int selectedRow = jobsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a job first."
            );
            return null;
        }

        return jobs.get(jobsTable.convertRowIndexToModel(selectedRow));
    }

    private JCheckBox[] createCheckboxes(String[] options) {

        JCheckBox[] boxes = new JCheckBox[options.length];

        for (int i = 0; i < options.length; i++) {
            boxes[i] = new JCheckBox(options[i]);
            boxes[i].setBackground(Color.WHITE);
            boxes[i].setFont(new Font("Arial", Font.PLAIN, 12));
        }

        return boxes;
    }

    private void setSelectedValues(
        JCheckBox[] boxes, String savedValues
    ) {

        Set<String> selected = new HashSet<>();

        if (savedValues != null && !savedValues.trim().isEmpty()) {
            for (String value : savedValues.split(",")) {
                selected.add(value.trim().toLowerCase());
            }
        }

        for (JCheckBox box : boxes) {
            box.setSelected(
                selected.contains(box.getText().trim().toLowerCase())
            );
        }
    }

    private String getSelectedValues(JCheckBox[] boxes) {

        List<String> selected = new ArrayList<>();

        for (JCheckBox box : boxes) {
            if (box.isSelected()) {
                selected.add(box.getText());
            }
        }

        return String.join(", ", selected);
    }

    private JPanel createSelectionPanel(
        String title, String instruction, JCheckBox[] boxes
    ) {

        JPanel panel = new JPanel(new BorderLayout(5, 8));
        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(
                    new Color(215, 222, 235)
                ),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                NAVY
            )
        );

        JLabel guide = new JLabel(instruction);
        guide.setFont(new Font("Arial", Font.PLAIN, 11));
        guide.setForeground(Color.GRAY);

        JPanel checkboxPanel = new JPanel(
            new GridLayout(0, 2, 8, 5)
        );

        checkboxPanel.setBackground(Color.WHITE);

        for (JCheckBox box : boxes) {
            checkboxPanel.add(box);
        }

        panel.add(guide, BorderLayout.NORTH);
        panel.add(checkboxPanel, BorderLayout.CENTER);

        return panel;
    }

    // LOAD PREVIOUSLY SAVED WORKING DAYS AND TIMES
    private void loadJobSchedules(
        int jobId,
        JCheckBox[] dayBoxes,
        JTextField startField,
        JTextField endField
    ) {

        String sql =
            "SELECT working_day, start_time, end_time "
            + "FROM job_schedules WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, jobId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean firstSchedule = true;

                while (rs.next()) {

                    String savedDay = rs.getString("working_day");

                    for (JCheckBox box : dayBoxes) {
                        if (box.getText().equalsIgnoreCase(savedDay)) {
                            box.setSelected(true);
                        }
                    }

                    if (firstSchedule) {

                        Time start = rs.getTime("start_time");
                        Time end = rs.getTime("end_time");

                        if (start != null) {
                            startField.setText(
                                start.toString().substring(0, 5)
                            );
                        }

                        if (end != null) {
                            endField.setText(
                                end.toString().substring(0, 5)
                            );
                        }

                        firstSchedule = false;
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load job schedules: " + e.getMessage()
            );
        }
    }

    // AUTOMATICALLY COUNT SELECTED DAYS
    private int countSelectedDays(JCheckBox[] dayBoxes) {

        int count = 0;

        for (JCheckBox box : dayBoxes) {
            if (box.isSelected()) {
                count++;
            }
        }

        return count;
    }

    // SAVE SELECTED DAYS AND TIMES
    private boolean saveJobSchedules(
        int jobId,
        JCheckBox[] dayBoxes,
        Time startTime,
        Time endTime
    ) {

        String deleteSQL =
            "DELETE FROM job_schedules WHERE job_id = ?";

        String insertSQL =
            "INSERT INTO job_schedules "
            + "(job_id, working_day, start_time, end_time) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement deletePS =
                         conn.prepareStatement(deleteSQL)) {

                    deletePS.setInt(1, jobId);
                    deletePS.executeUpdate();
                }

                try (PreparedStatement insertPS =
                         conn.prepareStatement(insertSQL)) {

                    for (JCheckBox box : dayBoxes) {

                        if (box.isSelected()) {

                            insertPS.setInt(1, jobId);
                            insertPS.setString(2, box.getText());
                            insertPS.setTime(3, startTime);
                            insertPS.setTime(4, endTime);

                            insertPS.addBatch();
                        }
                    }

                    insertPS.executeBatch();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save working schedule: " + e.getMessage()
            );

            return false;
        }
    }

    // EDIT JOB
    private void editJob() {

        Job job = getSelectedJob();

        if (job == null) {
            return;
        }

        JTextField titleField = new JTextField(job.getJobTitle());

        String[] categories = {
            "Retail", "Food & Beverage", "Education",
            "IT & Technology", "Customer Service",
            "Administrative", "Event Crew", "Other"
        };

        JComboBox<String> categoryBox =
            new JComboBox<>(categories);

        categoryBox.setSelectedItem(job.getCategory());

        JTextArea descriptionArea =
            new JTextArea(job.getJobDescription(), 4, 25);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JTextField locationField =
            new JTextField(job.getLocation());

        JTextField rateField =
            new JTextField(String.valueOf(job.getHourlyRate()));

        JTextField hoursField =
            new JTextField(String.valueOf(job.getHoursPerDay()));

        JCheckBox[] skillBoxes = createCheckboxes(SKILLS);
        JCheckBox[] interestBoxes = createCheckboxes(INTERESTS);
        JCheckBox[] dayBoxes = createCheckboxes(DAYS);

        setSelectedValues(skillBoxes, job.getRequiredSkills());
        setSelectedValues(interestBoxes, job.getRequiredInterests());

        JTextField startTimeField = new JTextField("09:00");
        JTextField endTimeField = new JTextField("17:00");

        JLabel daysCountLabel = new JLabel("Selected working days: 0");

        daysCountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        daysCountLabel.setForeground(BLUE);

        Runnable updateDayCount = () -> {
            daysCountLabel.setText(
                "Selected working days: " + countSelectedDays(dayBoxes)
            );
        };

        for (JCheckBox box : dayBoxes) {
            box.addActionListener(e -> updateDayCount.run());
        }

        // LOAD EXISTING SCHEDULES
        loadJobSchedules(
            job.getJobId(),
            dayBoxes,
            startTimeField,
            endTimeField
        );

        updateDayCount.run();

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 15, 10, 15));
        panel.setBackground(Color.WHITE);

        addEditField(panel, "Job Title:", titleField);
        addEditField(panel, "Category:", categoryBox);

        addEditField(
            panel, "Description:", new JScrollPane(descriptionArea)
        );

        addEditField(panel, "Location:", locationField);
        addEditField(panel, "Hourly Rate (RM):", rateField);
        addEditField(panel, "Hours Per Day:", hoursField);

        // WORKING DAYS
        JPanel daysPanel = createSelectionPanel(
            "Working Days",
            "Select the days the employee needs to work:",
            dayBoxes
        );

        daysPanel.add(daysCountLabel, BorderLayout.SOUTH);

        panel.add(daysPanel);
        panel.add(Box.createVerticalStrut(10));

        addEditField(
            panel,
            "Start Time (HH:mm):",
            startTimeField
        );

        addEditField(
            panel,
            "End Time (HH:mm):",
            endTimeField
        );

        panel.add(createSelectionPanel(
            "Required Skills",
            "Select all skills required for this job:",
            skillBoxes
        ));

        panel.add(Box.createVerticalStrut(12));

        panel.add(createSelectionPanel(
            "Required Interests",
            "Select all areas related to this job:",
            interestBoxes
        ));

        JScrollPane editScroll = new JScrollPane(panel);
        editScroll.setPreferredSize(new Dimension(550, 650));
        editScroll.getVerticalScrollBar().setUnitIncrement(16);

        int result = JOptionPane.showConfirmDialog(
            this,
            editScroll,
            "Edit Job Advertisement",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String skills = getSelectedValues(skillBoxes);
        String interests = getSelectedValues(interestBoxes);

        if (skills.isEmpty() || interests.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one required skill "
                + "and one required interest."
            );

            return;
        }

        int selectedDays = countSelectedDays(dayBoxes);

        if (selectedDays == 0) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one working day."
            );

            return;
        }

        try {

            double rate = Double.parseDouble(rateField.getText().trim());
            double hours = Double.parseDouble(hoursField.getText().trim());

            if (titleField.getText().trim().isEmpty()
                    || descriptionArea.getText().trim().isEmpty()
                    || locationField.getText().trim().isEmpty()
                    || rate <= 0
                    || hours <= 0
                    || hours > 24) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid job details."
                );

                return;
            }

            // VALIDATE TIME FORMAT
            Time startTime;
            Time endTime;

            try {

                if (!startTimeField.getText().trim()
                        .matches("^([01]\\d|2[0-3]):[0-5]\\d$")
                        || !endTimeField.getText().trim()
                        .matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {

                    throw new IllegalArgumentException();
                }

                startTime = Time.valueOf(
                    startTimeField.getText().trim() + ":00"
                );

                endTime = Time.valueOf(
                    endTimeField.getText().trim() + ":00"
                );

                if (!startTime.before(endTime)) {
                    JOptionPane.showMessageDialog(
                        this,
                        "End time must be later than start time."
                    );
                    return;
                }

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter time in HH:mm format, "
                    + "for example 09:00 or 17:30."
                );

                return;
            }

            // UPDATE JOB DETAILS
            job.setJobTitle(titleField.getText().trim());
            job.setCategory(categoryBox.getSelectedItem().toString());
            job.setJobDescription(descriptionArea.getText().trim());
            job.setLocation(locationField.getText().trim());
            job.setHourlyRate(rate);
            job.setHoursPerDay(hours);

            // DAYS PER WEEK IS AUTOMATICALLY CALCULATED
            job.setDaysPerWeek(selectedDays);

            job.setRequiredSkills(skills);
            job.setRequiredInterests(interests);

            boolean success = jobDAO.updateJob(job);

            if (!success) {

                JOptionPane.showMessageDialog(
                    this, "Unable to update job details."
                );

                return;
            }

            // SAVE THE SELECTED WORKING DAYS AND TIMES
            boolean scheduleSuccess = saveJobSchedules(
                job.getJobId(),
                dayBoxes,
                startTime,
                endTime
            );

            if (scheduleSuccess) {

                JOptionPane.showMessageDialog(
                    this,
                    "Job updated successfully!\n\n"
                    + "Working days: " + selectedDays + " day(s) per week\n"
                    + "Working time: " + startTime + " - " + endTime
                    + "\n\nYour job is now waiting for admin approval."
                );

                loadJobs();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numbers for rate and hours."
            );
        }
    }

    private void addEditField(
        JPanel panel, String labelText, JComponent field
    ) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(NAVY);

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 35)
        );

        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(
            new BoxLayout(fieldPanel, BoxLayout.Y_AXIS)
        );

        fieldPanel.setBackground(Color.WHITE);
        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(5));
        fieldPanel.add(field);
        fieldPanel.add(Box.createVerticalStrut(10));

        panel.add(fieldPanel);
    }

    // SOFT DELETE JOB
    private void deactivateJob() {

        Job job = getSelectedJob();

        if (job == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to deactivate this job?\n"
            + job.getJobTitle(),
            "Confirm Deactivation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE jobs SET is_active = FALSE "
                   + "WHERE job_id = ? AND employer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, job.getJobId());
            ps.setInt(2, employerId);

            if (ps.executeUpdate() > 0) {

                JOptionPane.showMessageDialog(
                    this, "Job deactivated successfully!"
                );

                loadJobs();

            } else {

                JOptionPane.showMessageDialog(
                    this, "Unable to deactivate job."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Error: " + e.getMessage()
            );
        }
    }
}
