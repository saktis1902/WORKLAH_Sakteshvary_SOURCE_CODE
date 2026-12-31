
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.User;
import model.Student;
import model.Job;
import model.StudentAvailability;
import model.JobSchedule;
import utils.SmartMatching;
import utils.SmartMatching.MatchBreakdown;

public class SmartMatchingPage extends JFrame {

    private User user;
    private int studentId;

    private JTable matchTable;
    private DefaultTableModel tableModel;

    private List<Job> matchedJobs = new ArrayList<>();

    public SmartMatchingPage(User user) {

        this.user = user;

        setTitle("WORKLAH! - Smart Job Matching");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // HEADING
        JLabel heading = new JLabel("Smart Job Matching");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(30, 60, 120));

        JLabel description = new JLabel(
            "Find jobs that match your skills, interests and availability."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(heading);
        topPanel.add(description);

        // TABLE
        String[] columns = {
            "Job ID",
            "Job Title",
            "Company",
            "Category",
            "Location",
            "Hourly Rate (RM)",
            "Match Percentage"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        matchTable = new JTable(tableModel);
        matchTable.setRowHeight(30);
        matchTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        matchTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(matchTable);

        // BUTTONS
        JButton calculateButton = new JButton("CALCULATE MATCH");
        JButton detailsButton = new JButton("VIEW MATCH DETAILS");
        JButton closeButton = new JButton("CLOSE");

        calculateButton.setBackground(new Color(40, 100, 180));
        calculateButton.setForeground(Color.WHITE);

        detailsButton.setBackground(new Color(30, 140, 100));
        detailsButton.setForeground(Color.WHITE);

        closeButton.setBackground(Color.GRAY);
        closeButton.setForeground(Color.WHITE);

        calculateButton.setFocusPainted(false);
        detailsButton.setFocusPainted(false);
        closeButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);

        buttonPanel.add(calculateButton);
        buttonPanel.add(detailsButton);
        buttonPanel.add(closeButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        calculateButton.addActionListener(e -> calculateMatches());
        detailsButton.addActionListener(e -> showMatchDetails());
        closeButton.addActionListener(e -> dispose());

        findStudentId();

        if (studentId > 0) {
            calculateMatches();
        }
    }

    // FIND STUDENT ID
    private void findStudentId() {

        String sql =
            "SELECT student_id FROM student_profiles WHERE user_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement(sql)
        ) {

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

    // CALCULATE JOB MATCHES
    private void calculateMatches() {

        tableModel.setRowCount(0);
        matchedJobs.clear();

        if (studentId <= 0) {
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            Student student = getStudentProfile(con);

            if (student == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Student profile not found."
                );
                return;
            }

            List<StudentAvailability> availability =
                getStudentAvailability(con);

            List<Job> jobs = getApprovedJobs(con);

            for (Job job : jobs) {

                List<JobSchedule> schedules =
                    getJobSchedules(con, job.getJobId());

                double percentage =
                    SmartMatching.calculateMatchPercentage(
                        student,
                        job,
                        availability,
                        schedules
                    );

                matchedJobs.add(job);

                String company =
                    getCompanyName(con, job.getEmployerId());

                Object[] row = {
                    job.getJobId(),
                    job.getJobTitle(),
                    company,
                    job.getCategory(),
                    job.getLocation(),
                    job.getHourlyRate(),
                    String.format("%.1f%%", percentage)
                };

                tableModel.addRow(row);
            }

            if (tableModel.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "No approved jobs are available yet."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error calculating matches: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // VIEW MATCH DETAILS
    private void showMatchDetails() {

        int selectedRow = matchTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a job first."
            );

            return;
        }

        int jobIndex = matchTable.convertRowIndexToModel(selectedRow);
        Job selectedJob = matchedJobs.get(jobIndex);

        try (Connection con = DBConnection.getConnection()) {

            Student student = getStudentProfile(con);

            List<StudentAvailability> availability =
                getStudentAvailability(con);

            List<JobSchedule> schedules =
                getJobSchedules(con, selectedJob.getJobId());

            MatchBreakdown result =
                SmartMatching.calculateBreakdown(
                    student,
                    selectedJob,
                    availability,
                    schedules
                );

            displayBreakdown(selectedJob, result);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to load match details: " + e.getMessage()
            );
        }
    }

    // DISPLAY MATCH BREAKDOWN
    private void displayBreakdown(
        Job job,
        MatchBreakdown result
    ) {

        JDialog dialog = new JDialog(
            this,
            "Job Match Calculation Details",
            true
        );

        dialog.setSize(520, 470);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel(job.getJobTitle());
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(new Color(30, 60, 120));

        JLabel subtitle = new JLabel(
            "How your job match percentage is calculated"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(20));

        addScoreRow(
            panel,
            "Skills Matching (40%)",
            result.getSkillsScore(),
            result.getSkillsContribution()
        );

        addScoreRow(
            panel,
            "Interests Matching (20%)",
            result.getInterestsScore(),
            result.getInterestsContribution()
        );

        addScoreRow(
            panel,
            "Schedule Matching (40%)",
            result.getScheduleScore(),
            result.getScheduleContribution()
        );

        panel.add(Box.createVerticalStrut(15));

        JSeparator separator = new JSeparator();
        panel.add(separator);

        panel.add(Box.createVerticalStrut(15));

        JLabel formula = new JLabel(
            "Final Score = Sum of Weighted Contributions"
        );
        formula.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(formula);

        JLabel finalScore = new JLabel(
            String.format(
                "FINAL MATCH: %.2f%%",
                result.getFinalPercentage()
            )
        );

        finalScore.setFont(new Font("Arial", Font.BOLD, 25));
        finalScore.setForeground(new Color(30, 140, 100));

        panel.add(Box.createVerticalStrut(12));
        panel.add(finalScore);

        JButton closeButton = new JButton("CLOSE");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(closeButton);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // ADD INDIVIDUAL SCORE ROW
    private void addScoreRow(
        JPanel panel,
        String label,
        double score,
        double contribution
    ) {

        JLabel heading = new JLabel(label);
        heading.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel scoreLabel = new JLabel(
            String.format(
                "Match: %.1f%%     Contribution: %.2f%%",
                score * 100,
                contribution
            )
        );

        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue((int) Math.round(score * 100));
        progress.setStringPainted(true);
        progress.setString(
            String.format("%.1f%%", score * 100)
        );
        progress.setMaximumSize(new Dimension(450, 22));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(progress);
        panel.add(Box.createVerticalStrut(5));
        panel.add(scoreLabel);
        panel.add(Box.createVerticalStrut(15));
    }

    // GET STUDENT PROFILE
    private Student getStudentProfile(Connection con)
        throws SQLException {

        String sql =
            "SELECT u.user_id, u.full_name, u.email, u.password, " +
            "u.role, u.is_active, sp.student_id, sp.matric_no, " +
            "sp.course, sp.skills, sp.interests " +
            "FROM users u " +
            "JOIN student_profiles sp ON u.user_id = sp.user_id " +
            "WHERE u.user_id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    Student student = new Student();

                    student.setUserId(rs.getInt("user_id"));
                    student.setFullName(rs.getString("full_name"));
                    student.setEmail(rs.getString("email"));
                    student.setPassword(rs.getString("password"));
                    student.setRole(rs.getString("role"));
                    student.setActive(rs.getBoolean("is_active"));

                    student.setStudentId(rs.getInt("student_id"));
                    student.setMatricNo(rs.getString("matric_no"));
                    student.setCourse(rs.getString("course"));
                    student.setSkills(rs.getString("skills"));
                    student.setInterests(rs.getString("interests"));

                    return student;
                }
            }
        }

        return null;
    }

    // GET STUDENT AVAILABILITY
    private List<StudentAvailability> getStudentAvailability(
        Connection con
    ) throws SQLException {

        List<StudentAvailability> list = new ArrayList<>();

        String sql =
            "SELECT * FROM student_availability WHERE student_id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, studentId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    StudentAvailability a =
                        new StudentAvailability();

                    a.setAvailabilityId(
                        rs.getInt("availability_id")
                    );

                    a.setStudentId(rs.getInt("student_id"));
                    a.setAvailableDay(rs.getString("available_day"));
                    a.setStartTime(rs.getTime("start_time"));
                    a.setEndTime(rs.getTime("end_time"));

                    list.add(a);
                }
            }
        }

        return list;
    }

    // GET APPROVED JOBS
    private List<Job> getApprovedJobs(Connection con)
        throws SQLException {

        List<Job> list = new ArrayList<>();

        String sql =
            "SELECT * FROM jobs " +
            "WHERE is_active = TRUE " +
            "AND approval_status = 'APPROVED'";

        try (
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()
        ) {

            while (rs.next()) {

                Job job = new Job();

                job.setJobId(rs.getInt("job_id"));
                job.setEmployerId(rs.getInt("employer_id"));
                job.setJobTitle(rs.getString("job_title"));
                job.setCategory(rs.getString("category"));
                job.setJobDescription(
                    rs.getString("job_description")
                );
                job.setLocation(rs.getString("location"));
                job.setHourlyRate(rs.getDouble("hourly_rate"));
                job.setHoursPerDay(rs.getInt("hours_per_day"));
                job.setDaysPerWeek(rs.getInt("days_per_week"));
                job.setRequiredSkills(
                    rs.getString("required_skills")
                );
                job.setRequiredInterests(
                    rs.getString("required_interests")
                );
                job.setActive(rs.getBoolean("is_active"));
                job.setApprovalStatus(
                    rs.getString("approval_status")
                );

                list.add(job);
            }
        }

        return list;
    }

    // GET JOB SCHEDULES
    private List<JobSchedule> getJobSchedules(
        Connection con,
        int jobId
    ) throws SQLException {

        List<JobSchedule> list = new ArrayList<>();

        String sql =
            "SELECT * FROM job_schedules WHERE job_id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, jobId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    JobSchedule schedule = new JobSchedule();

                    schedule.setScheduleId(
                        rs.getInt("schedule_id")
                    );

                    schedule.setJobId(rs.getInt("job_id"));
                    schedule.setWorkingDay(
                        rs.getString("working_day")
                    );
                    schedule.setStartTime(
                        rs.getTime("start_time")
                    );
                    schedule.setEndTime(
                        rs.getTime("end_time")
                    );

                    list.add(schedule);
                }
            }
        }

        return list;
    }

    // GET COMPANY NAME
    private String getCompanyName(
        Connection con,
        int employerId
    ) throws SQLException {

        String sql =
            "SELECT company_name FROM employer_profiles " +
            "WHERE employer_id = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, employerId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("company_name");
                }
            }
        }

        return "Unknown Company";
    }
}
