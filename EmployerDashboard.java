
package view;

import javax.swing.*;
import java.awt.*;
import model.User;

public class EmployerDashboard extends JFrame {

    private User user;

    public EmployerDashboard(User user) {

        this.user = user;

        setTitle("WORKLAH! - Employer Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 248, 253));

        // TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(24, 45, 85));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel logo = new JLabel("WORKLAH!");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);

        JLabel welcome = new JLabel("Welcome, " + user.getFullName());
        welcome.setFont(new Font("Arial", Font.BOLD, 14));
        welcome.setForeground(Color.WHITE);

        topPanel.add(logo, BorderLayout.WEST);
        topPanel.add(welcome, BorderLayout.EAST);

        // SIDEBAR
        JPanel sidebar = new JPanel(new GridLayout(5, 1, 5, 10));
        sidebar.setBackground(new Color(24, 45, 85));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

        String[] menuItems = {
            "Dashboard",
            "Post a Job",
            "Manage Jobs",
            "Applications",
            "Company Profile"
        };

        for (String item : menuItems) {

            JButton button = new JButton(item);
            styleMenuButton(button);

            button.addActionListener(e -> {

                switch (item) {

                    case "Dashboard":
                        JOptionPane.showMessageDialog(this,
                                "You are already on the dashboard.");
                        break;

                    case "Post a Job":
                        openPostJobPage();
                        break;

                    case "Manage Jobs":
                        openManageJobsPage();
                        break;

                    case "Applications":
                        openApplicationsPage();
                        break;

                    case "Company Profile":
                        openCompanyProfilePage();
                        break;
                }
            });

            sidebar.add(button);
        }

        // MAIN CONTENT
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(245, 248, 253));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 35, 35, 35));

        JLabel heading = new JLabel("Employer Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(24, 45, 85));

        JLabel subtitle = new JLabel(
                "Manage your job advertisements and applicants."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        contentPanel.add(heading);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(subtitle);
        contentPanel.add(Box.createVerticalStrut(35));

        // DASHBOARD CARDS
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setBackground(new Color(245, 248, 253));

        String[] cardTitles = {
            "Post a New Job",
            "Manage Job Listings",
            "View Applications",
            "Company Profile"
        };

        String[] descriptions = {
            "Advertise new part-time opportunities.",
            "View and update your job advertisements.",
            "Review student applications.",
            "Manage your company information."
        };

        for (int i = 0; i < cardTitles.length; i++) {

            final int cardIndex = i;

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);

            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 235)),
                    BorderFactory.createEmptyBorder(25, 20, 25, 20)
            ));

            JLabel cardTitle = new JLabel(cardTitles[i]);
            cardTitle.setFont(new Font("Arial", Font.BOLD, 17));
            cardTitle.setForeground(new Color(24, 45, 85));

            JLabel description = new JLabel(
                    "<html>" + descriptions[i] + "</html>"
            );

            description.setFont(new Font("Arial", Font.PLAIN, 13));

            card.add(cardTitle);
            card.add(Box.createVerticalStrut(15));
            card.add(description);

            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            card.addMouseListener(new java.awt.event.MouseAdapter() {

                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {

                    switch (cardIndex) {

                        case 0:
                            openPostJobPage();
                            break;

                        case 1:
                            openManageJobsPage();
                            break;

                        case 2:
                            openApplicationsPage();
                            break;

                        case 3:
                            openCompanyProfilePage();
                            break;
                    }
                }
            });

            cardsPanel.add(card);
        }

        contentPanel.add(cardsPanel);

        // LOGOUT
        JButton logoutButton = new JButton("LOGOUT");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(190, 55, 55));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.setBackground(new Color(245, 248, 253));
        bottomPanel.add(logoutButton);

        logoutButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // OPEN POST JOB PAGE
    private void openPostJobPage() {
        new PostJobPage(user).setVisible(true);
    }

    // OPEN MANAGE JOBS PAGE
    private void openManageJobsPage() {
        new ManageJobsPage(user).setVisible(true);
    }

    // OPEN APPLICATIONS PAGE
    private void openApplicationsPage() {
        new ApplicationsPage(user).setVisible(true);
    }

    // OPEN COMPANY PROFILE PAGE
    private void openCompanyProfilePage() {
        new CompanyProfilePage(user).setVisible(true);
    }

    // STYLE SIDEBAR BUTTONS
    private void styleMenuButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(45, 105, 190));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
