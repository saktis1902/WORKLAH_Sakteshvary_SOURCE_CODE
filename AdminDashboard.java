

package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import model.User;
import database.DBConnection;

public class AdminDashboard extends JFrame {

    private User user;

    private JLabel employerCountLabel;
    private JLabel jobCountLabel;
    private JLabel applicationCountLabel;
    private JLabel studentCountLabel;

    private JPanel chartsContainer;

    public AdminDashboard(User user) {

        this.user = user;

        setTitle("WORKLAH! - Admin Dashboard");
        setSize(1150, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 248, 253));

        // =================================
        // TOP PANEL
        // =================================

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(24, 45, 85));
        topPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel logo = new JLabel("WORKLAH! ADMIN");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);

        JLabel welcome = new JLabel(
                "Welcome, " + user.getFullName()
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 14));
        welcome.setForeground(Color.WHITE);

        topPanel.add(logo, BorderLayout.WEST);
        topPanel.add(welcome, BorderLayout.EAST);

        // =================================
        // SIDEBAR
        // =================================

        JPanel sidebar = new JPanel(
                new GridLayout(4, 1, 5, 10)
        );

        sidebar.setBackground(new Color(24, 45, 85));
        sidebar.setPreferredSize(new Dimension(220, 0));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 25, 15)
        );

        String[] menuItems = {
            "Dashboard",
            "Verify Employers",
            "Approve Jobs",
            "Logout"
        };

        for (String item : menuItems) {

            JButton button = new JButton(item);
            styleMenuButton(button);

            button.addActionListener(e -> {

                switch (item) {

                    case "Dashboard":
                        refreshDashboard();
                        break;

                    case "Verify Employers":
                        openEmployerVerification();
                        break;

                    case "Approve Jobs":
                        openJobApproval();
                        break;

                    case "Logout":
                        new LoginPage().setVisible(true);
                        dispose();
                        break;
                }
            });

            sidebar.add(button);
        }

        // =================================
        // MAIN CONTENT
        // =================================

        JPanel contentPanel = new JPanel();

        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
        );

        contentPanel.setBackground(new Color(245, 248, 253));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(35, 30, 35, 30)
        );

        JLabel heading = new JLabel("Admin Dashboard");

        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(24, 45, 85));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Monitor users, employers and job advertisements."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(heading);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(subtitle);
        contentPanel.add(Box.createVerticalStrut(30));

        // =================================
        // STATISTICS CARDS
        // =================================

        JPanel cardsPanel = new JPanel(
                new GridLayout(2, 2, 20, 20)
        );

        cardsPanel.setBackground(new Color(245, 248, 253));
        cardsPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 220)
        );

        employerCountLabel = new JLabel("0");
        jobCountLabel = new JLabel("0");
        applicationCountLabel = new JLabel("0");
        studentCountLabel = new JLabel("0");

        cardsPanel.add(
                createCard("Pending Employers", employerCountLabel)
        );

        cardsPanel.add(
                createCard("Pending Jobs", jobCountLabel)
        );

        cardsPanel.add(
                createCard("Total Applications", applicationCountLabel)
        );

        cardsPanel.add(
                createCard("Total Students", studentCountLabel)
        );

        cardsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(cardsPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // =================================
        // REFRESH BUTTON
        // =================================

        JButton refreshButton = new JButton("REFRESH STATISTICS");

        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(45, 105, 190));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        refreshButton.addActionListener(e -> refreshDashboard());

        contentPanel.add(refreshButton);
        contentPanel.add(Box.createVerticalStrut(30));

        // =================================
        // CHART HEADING
        // =================================

        JLabel chartHeading = new JLabel("Analytics Overview");

        chartHeading.setFont(new Font("Arial", Font.BOLD, 23));
        chartHeading.setForeground(new Color(24, 45, 85));
        chartHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(chartHeading);
        contentPanel.add(Box.createVerticalStrut(15));

        // =================================
        // CHART CONTAINER
        // =================================

        chartsContainer = new JPanel(new BorderLayout());

        chartsContainer.setBackground(
                new Color(245, 248, 253)
        );

        chartsContainer.setPreferredSize(
                new Dimension(800, 650)
        );

        chartsContainer.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 650)
        );

        chartsContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        refreshCharts();

        contentPanel.add(chartsContainer);

        // =================================
        // SCROLL PANE
        // =================================

        JScrollPane scrollPane = new JScrollPane(contentPanel);

        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        refreshDashboard();
    }

    // =================================
    // CREATE STATISTICS CARD
    // =================================

    private JPanel createCard(String title, JLabel countLabel) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(220, 225, 235)
                    ),
                    BorderFactory.createEmptyBorder(
                            25, 20, 25, 20
                    )
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        titleLabel.setForeground(new Color(24, 45, 85));

        countLabel.setFont(
                new Font("Arial", Font.BOLD, 32)
        );

        countLabel.setForeground(new Color(45, 105, 190));

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(countLabel);

        return card;
    }

    // =================================
    // REFRESH DASHBOARD
    // =================================

    private void refreshDashboard() {

        loadStatistics();
        refreshCharts();
    }

    // =================================
    // LOAD DASHBOARD STATISTICS
    // =================================

    private void loadStatistics() {

        String sql =
                "SELECT " +
                "(SELECT COUNT(*) FROM employer_profiles WHERE is_verified = FALSE) AS employers, " +
                "(SELECT COUNT(*) FROM jobs WHERE approval_status = 'PENDING' AND is_active = TRUE) AS jobs, " +
                "(SELECT COUNT(*) FROM applications) AS applications, " +
                "(SELECT COUNT(*) FROM student_profiles) AS students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                employerCountLabel.setText(
                        String.valueOf(rs.getInt("employers"))
                );

                jobCountLabel.setText(
                        String.valueOf(rs.getInt("jobs"))
                );

                applicationCountLabel.setText(
                        String.valueOf(rs.getInt("applications"))
                );

                studentCountLabel.setText(
                        String.valueOf(rs.getInt("students"))
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading statistics: " + e.getMessage()
            );
        }
    }

    // =================================
    // REFRESH CHARTS
    // =================================

    private void refreshCharts() {

        if (chartsContainer == null) {
            return;
        }

        chartsContainer.removeAll();

        DashboardChartPanel chartPanel =
                new DashboardChartPanel();

        chartsContainer.add(
                chartPanel,
                BorderLayout.CENTER
        );

        chartsContainer.revalidate();
        chartsContainer.repaint();
    }

    // =================================
    // OPEN EMPLOYER VERIFICATION
    // =================================

    private void openEmployerVerification() {
        new EmployerVerificationPage(user).setVisible(true);
    }

    // =================================
    // OPEN JOB APPROVAL
    // =================================

    private void openJobApproval() {
        new JobApprovalPage(user).setVisible(true);
    }

    // =================================
    // STYLE SIDEBAR BUTTONS
    // =================================

    private void styleMenuButton(JButton button) {

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(new Color(45, 105, 190));
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }
}
