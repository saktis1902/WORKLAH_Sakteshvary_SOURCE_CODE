
package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.User;

public class PostJobPage extends JFrame {

    private User user;

    private JTextField titleField;
    private JComboBox<String> categoryBox;
    private JTextArea descriptionArea;
    private JTextField locationField;
    private JTextField rateField;
    private JTextField hoursField;
    private JTextField daysField;

    private JCheckBox[] skillBoxes;
    private JCheckBox[] interestBoxes;
    private JCheckBox[] dayBoxes;

    private JComboBox<String> startTimeBox;
    private JComboBox<String> endTimeBox;

    private final Color NAVY = new Color(25, 45, 85);
    private final Color BLUE = new Color(35, 90, 180);

    private final String[] SKILLS = {
        "Communication",
        "Microsoft Excel",
        "Microsoft Word",
        "Canva",
        "Programming",
        "Customer Service",
        "Teamwork",
        "Problem Solving",
        "Time Management",
        "Graphic Design"
    };

    private final String[] INTERESTS = {
        "Administration",
        "Retail",
        "Food & Beverage",
        "Education",
        "Technology",
        "Customer Service",
        "Marketing",
        "Event Management",
        "Data Entry",
        "Design"
    };

    private final String[] DAYS = {
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday"
    };

    public PostJobPage(User user) {

        this.user = user;

        setTitle("WORKLAH! - Post a Job");
        setSize(900, 950);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();
    }

    // CREATE INTERFACE
    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // HEADER
        JLabel heading = new JLabel("Post a New Job");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
            "Fill in the details below to advertise your job opportunity."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel headingGroup = new JPanel();
        headingGroup.setLayout(
            new BoxLayout(headingGroup, BoxLayout.Y_AXIS)
        );
        headingGroup.setBackground(new Color(245, 247, 250));

        headingGroup.add(heading);
        headingGroup.add(Box.createVerticalStrut(7));
        headingGroup.add(subtitle);

        mainPanel.add(headingGroup, BorderLayout.NORTH);

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // FIELDS
        titleField = new JTextField();

        categoryBox = new JComboBox<>(new String[]{
            "Retail",
            "Food & Beverage",
            "Education",
            "IT & Technology",
            "Customer Service",
            "Administrative",
            "Event Crew",
            "Other"
        });

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        locationField = new JTextField();
        rateField = new JTextField();
        hoursField = new JTextField();

        daysField = new JTextField("0");
        daysField.setEditable(false);
        daysField.setBackground(new Color(240, 243, 248));

        skillBoxes = createCheckboxes(SKILLS);
        interestBoxes = createCheckboxes(INTERESTS);
        dayBoxes = createCheckboxes(DAYS);

        int row = 0;

        addFormField(formPanel, gbc, row++, "Job Title", titleField);
        addFormField(formPanel, gbc, row++, "Category", categoryBox);

        JScrollPane descriptionScroll =
            new JScrollPane(descriptionArea);

        addFormField(
            formPanel, gbc, row++,
            "Job Description", descriptionScroll
        );

        addFormField(formPanel, gbc, row++, "Location", locationField);
        addFormField(formPanel, gbc, row++, "Hourly Rate (RM)", rateField);
        addFormField(formPanel, gbc, row++, "Hours Per Day", hoursField);

        // WORKING SCHEDULE
        JPanel schedulePanel = createSchedulePanel();

        addFormField(
            formPanel, gbc, row++,
            "Working Schedule", schedulePanel
        );

        // DAYS PER WEEK - AUTOMATIC COUNT
        addFormField(
            formPanel, gbc, row++,
            "Days Per Week (Automatic)", daysField
        );

        // SKILLS
        JPanel skillsPanel = createSelectionPanel(
            "Required Skills",
            "Select the skills required for this job:",
            skillBoxes
        );

        addFormField(
            formPanel, gbc, row++,
            "Skills", skillsPanel
        );

        // INTERESTS
        JPanel interestsPanel = createSelectionPanel(
            "Required Interests",
            "Select the areas related to this job:",
            interestBoxes
        );

        addFormField(
            formPanel, gbc, row++,
            "Interests", interestsPanel
        );

        // BUTTONS
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(Color.WHITE);

        JButton cancelButton = new JButton("CANCEL");
        JButton postButton = new JButton("POST JOB");

        styleButton(
            cancelButton,
            new Color(220, 225, 235),
            new Color(35, 45, 65)
        );

        styleButton(postButton, BLUE, Color.WHITE);

        cancelButton.addActionListener(e -> dispose());
        postButton.addActionListener(e -> postJob());

        buttonPanel.add(cancelButton);
        buttonPanel.add(postButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.SOUTH;

        formPanel.add(buttonPanel, gbc);

        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(null);

        mainPanel.add(formScroll, BorderLayout.CENTER);

        add(mainPanel);
    }

    // CREATE WORKING SCHEDULE PANEL
    private JPanel createSchedulePanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(
                    new Color(215, 222, 235)
                ),
                "Select Working Days and Hours",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                NAVY
            )
        );

        JLabel instruction = new JLabel(
            "Select the days employees are required to work:"
        );

        instruction.setFont(new Font("Arial", Font.PLAIN, 11));
        instruction.setForeground(Color.GRAY);

        JPanel dayPanel = new JPanel(
            new GridLayout(0, 3, 8, 5)
        );

        dayPanel.setBackground(Color.WHITE);

        for (JCheckBox box : dayBoxes) {
            dayPanel.add(box);

            box.addActionListener(e -> updateDaysCount());
        }

        JPanel timePanel = new JPanel(
            new GridLayout(2, 2, 8, 5)
        );

        timePanel.setBackground(Color.WHITE);

        startTimeBox = createTimeComboBox();
        endTimeBox = createTimeComboBox();

        timePanel.add(new JLabel("Start Time"));
        timePanel.add(new JLabel("End Time"));
        timePanel.add(startTimeBox);
        timePanel.add(endTimeBox);

        JPanel content = new JPanel(new BorderLayout(5, 8));
        content.setBackground(Color.WHITE);

        content.add(instruction, BorderLayout.NORTH);
        content.add(dayPanel, BorderLayout.CENTER);

        panel.add(content, BorderLayout.NORTH);
        panel.add(timePanel, BorderLayout.CENTER);

        return panel;
    }

    // CREATE TIME OPTIONS
    private JComboBox<String> createTimeComboBox() {

        List<String> times = new ArrayList<>();

        DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("hh:mm a");

        for (int hour = 0; hour < 24; hour++) {

            for (int minute : new int[]{0, 30}) {

                LocalTime time = LocalTime.of(hour, minute);
                times.add(time.format(formatter));
            }
        }

        JComboBox<String> box = new JComboBox<>(
            times.toArray(new String[0])
        );

        box.setSelectedItem("09:00 AM");

        return box;
    }

    // UPDATE AUTOMATIC DAYS COUNT
    private void updateDaysCount() {

        int count = 0;

        for (JCheckBox box : dayBoxes) {

            if (box.isSelected()) {
                count++;
            }
        }

        daysField.setText(String.valueOf(count));
    }

    // CREATE CHECKBOXES
    private JCheckBox[] createCheckboxes(String[] options) {

        JCheckBox[] boxes = new JCheckBox[options.length];

        for (int i = 0; i < options.length; i++) {

            boxes[i] = new JCheckBox(options[i]);
            boxes[i].setBackground(Color.WHITE);

            boxes[i].setFont(
                new Font("Arial", Font.PLAIN, 12)
            );
        }

        return boxes;
    }

    // CREATE SKILLS AND INTERESTS PANEL
    private JPanel createSelectionPanel(
        String title,
        String instruction,
        JCheckBox[] boxes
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

    // GET SELECTED VALUES
    private String getSelectedValues(JCheckBox[] boxes) {

        List<String> selected = new ArrayList<>();

        for (JCheckBox box : boxes) {

            if (box.isSelected()) {
                selected.add(box.getText());
            }
        }

        return String.join(", ", selected);
    }

    // GET SELECTED WORKING DAYS
    private List<String> getSelectedDays() {

        List<String> selected = new ArrayList<>();

        for (JCheckBox box : dayBoxes) {

            if (box.isSelected()) {
                selected.add(box.getText());
            }
        }

        return selected;
    }

    // CLEAR CHECKBOXES
    private void clearCheckboxes(JCheckBox[] boxes) {

        for (JCheckBox box : boxes) {
            box.setSelected(false);
        }
    }

    // ADD FORM FIELD
    private void addFormField(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String label,
        JComponent field
    ) {

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        gbc.weighty = 0;
        gbc.anchor = GridBagConstraints.NORTH;

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        fieldLabel.setForeground(
            new Color(40, 50, 70)
        );

        panel.add(fieldLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        panel.add(field, gbc);

        field.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );
    }

    // BUTTON DESIGN
    private void styleButton(
        JButton button,
        Color background,
        Color foreground
    ) {

        button.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(10, 20, 10, 20)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // GET EMPLOYER ID
    private int getEmployerId() {

        String sql =
            "SELECT employer_id FROM employer_profiles WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return -1;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, user.getUserId());

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt("employer_id");
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to retrieve employer details: "
                + e.getMessage()
            );
        }

        return -1;
    }

    // POST JOB AND SAVE SCHEDULES
    private void postJob() {

        if (titleField.getText().trim().isEmpty()
                || descriptionArea.getText().trim().isEmpty()
                || locationField.getText().trim().isEmpty()
                || rateField.getText().trim().isEmpty()
                || hoursField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill in all required fields.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String skills = getSelectedValues(skillBoxes);
        String interests = getSelectedValues(interestBoxes);

        if (skills.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one required skill."
            );

            return;
        }

        if (interests.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one required interest."
            );

            return;
        }

        List<String> selectedDays = getSelectedDays();

        if (selectedDays.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one working day."
            );

            return;
        }

        double rate;
        double hours;
        int days = selectedDays.size();

        LocalTime startTime;
        LocalTime endTime;

        try {

            rate = Double.parseDouble(
                rateField.getText().trim()
            );

            hours = Double.parseDouble(
                hoursField.getText().trim()
            );

            startTime = LocalTime.parse(
                startTimeBox.getSelectedItem().toString(),
                DateTimeFormatter.ofPattern("hh:mm a")
            );

            endTime = LocalTime.parse(
                endTimeBox.getSelectedItem().toString(),
                DateTimeFormatter.ofPattern("hh:mm a")
            );

            if (rate <= 0 || hours <= 0 || hours > 24) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid hourly rate and hours per day.",
                    "Invalid Information",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (!endTime.isAfter(startTime)) {

                JOptionPane.showMessageDialog(
                    this,
                    "End time must be later than start time.",
                    "Invalid Working Hours",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Hourly rate and hours must be valid numbers.",
                "Invalid Numbers",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int employerId = getEmployerId();

        if (employerId == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Employer profile not found. Please register as an employer first."
            );

            return;
        }

        // SAVE JOB AND SCHEDULES IN ONE TRANSACTION
        String jobSQL =
            "INSERT INTO jobs " +
            "(employer_id, job_title, category, job_description, " +
            "location, hourly_rate, hours_per_day, days_per_week, " +
            "required_skills, required_interests, is_active, approval_status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, 'PENDING')";

        String scheduleSQL =
            "INSERT INTO job_schedules " +
            "(job_id, working_day, start_time, end_time) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Database connection failed.");
            }

            conn.setAutoCommit(false);

            try {

                int jobId;

                try (
                    PreparedStatement ps = conn.prepareStatement(
                        jobSQL,
                        Statement.RETURN_GENERATED_KEYS
                    )
                ) {

                    ps.setInt(1, employerId);
                    ps.setString(2, titleField.getText().trim());
                    ps.setString(3, categoryBox.getSelectedItem().toString());
                    ps.setString(4, descriptionArea.getText().trim());
                    ps.setString(5, locationField.getText().trim());
                    ps.setDouble(6, rate);
                    ps.setDouble(7, hours);
                    ps.setInt(8, days);
                    ps.setString(9, skills);
                    ps.setString(10, interests);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Unable to retrieve the new job ID."
                            );
                        }

                        jobId = keys.getInt(1);
                    }
                }

                // SAVE EACH SELECTED WORKING DAY
                try (PreparedStatement ps =
                    conn.prepareStatement(scheduleSQL)) {

                    for (String day : selectedDays) {

                        ps.setInt(1, jobId);
                        ps.setString(2, day);
                        ps.setTime(3, Time.valueOf(startTime));
                        ps.setTime(4, Time.valueOf(endTime));

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                conn.commit();

                JOptionPane.showMessageDialog(
                    this,
                    "Job posted successfully!\n\n"
                    + "Working days: " + String.join(", ", selectedDays)
                    + "\nWorking hours: "
                    + startTime.format(
                        DateTimeFormatter.ofPattern("hh:mm a")
                    )
                    + " - "
                    + endTime.format(
                        DateTimeFormatter.ofPattern("hh:mm a")
                    )
                    + "\nDays per week: " + days
                    + "\n\nYour job is now waiting for admin approval.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();

            } catch (SQLException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to post job: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // CLEAR FORM
    private void clearForm() {

        titleField.setText("");
        categoryBox.setSelectedIndex(0);
        descriptionArea.setText("");
        locationField.setText("");
        rateField.setText("");
        hoursField.setText("");

        clearCheckboxes(skillBoxes);
        clearCheckboxes(interestBoxes);
        clearCheckboxes(dayBoxes);

        daysField.setText("0");

        startTimeBox.setSelectedItem("09:00 AM");
        endTimeBox.setSelectedItem("09:00 AM");
    }
}
