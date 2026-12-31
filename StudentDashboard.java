
package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import model.User;

public class StudentDashboard extends JFrame {

    private User user;

    public StudentDashboard(User user) {
        this.user = user;

        setTitle("WORKLAH! - Student Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 248, 253));

        // TOP NAVIGATION
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(24, 45, 85));
        topPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel logo = new JLabel("WORKLAH!");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);

        JLabel welcome = new JLabel(
            "Welcome, " + user.getFullName() + "  "
        );
        welcome.setFont(new Font("Arial", Font.BOLD, 14));
        welcome.setForeground(Color.WHITE);

        topPanel.add(logo, BorderLayout.WEST);
        topPanel.add(welcome, BorderLayout.EAST);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(7, 1, 5, 10));
        sidebar.setBackground(new Color(24, 45, 85));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 25, 15)
        );

        String[] menuItems = {
            "Dashboard",
            "Find Jobs",
            "My Applications",
            "My Availability",
            "Smart Job Matching",
            "Salary Calculator",
            "My Profile"
        };

        for (String item : menuItems) {
            JButton button = new JButton(item);

            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(45, 105, 190));
            button.setFocusPainted(false);
            button.setBorderPainted(false);

            switch (item) {
                case "Dashboard":
                    button.addActionListener(e ->
                        JOptionPane.showMessageDialog(
                            this,
                            "You are already on the Dashboard."
                        )
                    );
                    break;

                case "Find Jobs":
                    button.addActionListener(e -> openFindJobs());
                    break;

                case "My Applications":
                    button.addActionListener(e -> openApplications());
                    break;

                case "My Availability":
                    button.addActionListener(e -> openAvailability());
                    break;

                case "Smart Job Matching":
                    button.addActionListener(e -> openSmartMatching());
                    break;

                case "Salary Calculator":
                    button.addActionListener(e -> openSalaryCalculator());
                    break;

                case "My Profile":
                    button.addActionListener(e -> openMyProfile());
                    break;
            }

            sidebar.add(button);
        }

        // DASHBOARD CONTENT
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(
            new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
        );
        contentPanel.setBackground(new Color(245, 248, 253));
        contentPanel.setBorder(
            BorderFactory.createEmptyBorder(35, 35, 35, 35)
        );

        JLabel heading = new JLabel("Student Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(24, 45, 85));

        JLabel subtitle = new JLabel(
            "Find opportunities and manage your part-time work."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        contentPanel.add(heading);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(subtitle);
        contentPanel.add(Box.createVerticalStrut(35));

        // DASHBOARD CARDS
        JPanel cardsPanel = new JPanel(
            new GridLayout(2, 2, 20, 20)
        );
        cardsPanel.setBackground(new Color(245, 248, 253));

        String[] cardTitles = {
            "Find Part-Time Jobs",
            "My Applications",
            "Smart Job Matching",
            "Salary Calculator"
        };

        String[] descriptions = {
            "Explore available jobs around you.",
            "Track your job application status.",
            "Discover jobs matching your skills and schedule.",
            "Estimate your potential earnings."
        };

        for (int i = 0; i < cardTitles.length; i++) {

            final int cardIndex = i;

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

            JLabel cardTitle = new JLabel(cardTitles[i]);
            cardTitle.setFont(
                new Font("Arial", Font.BOLD, 17)
            );
            cardTitle.setForeground(new Color(24, 45, 85));

            JLabel cardDescription = new JLabel(
                "<html>" + descriptions[i] + "</html>"
            );
            cardDescription.setFont(
                new Font("Arial", Font.PLAIN, 13)
            );

            card.add(cardTitle);
            card.add(Box.createVerticalStrut(15));
            card.add(cardDescription);

            card.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
            );

            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    switch (cardIndex) {
                        case 0:
                            openFindJobs();
                            break;

                        case 1:
                            openApplications();
                            break;

                        case 2:
                            openSmartMatching();
                            break;

                        case 3:
                            openSalaryCalculator();
                            break;
                    }
                }
            });

            cardsPanel.add(card);
        }

        contentPanel.add(cardsPanel);

        // LOGOUT BUTTON
        JButton logoutButton = new JButton("LOGOUT");
        logoutButton.setFont(
            new Font("Arial", Font.BOLD, 12)
        );
        logoutButton.setBackground(new Color(190, 55, 55));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        bottomPanel.setBackground(new Color(245, 248, 253));
        bottomPanel.add(logoutButton);

        logoutButton.addActionListener(e -> {

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                new LoginPage().setVisible(true);
                dispose();
            }
        });

        // ADD EVERYTHING
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // OPEN FIND JOBS
    private void openFindJobs() {
        new FindJobsPage(user).setVisible(true);
    }

    // OPEN MY APPLICATIONS
    private void openApplications() {
        new MyApplicationsPage(user).setVisible(true);
    }

    // OPEN MY AVAILABILITY
    private void openAvailability() {
        new MyAvailabilityPage(user).setVisible(true);
    }

    // OPEN SMART JOB MATCHING
    private void openSmartMatching() {
        new SmartMatchingPage(user).setVisible(true);
    }

    // OPEN SALARY CALCULATOR
    private void openSalaryCalculator() {
        new SalaryCalculatorPage(user).setVisible(true);
    }

    // OPEN MY PROFILE
    private void openMyProfile() {
        new MyProfilePage(user).setVisible(true);
    }
}
