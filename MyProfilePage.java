
package view;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.User;

public class MyProfilePage extends JFrame {

    private User user;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField matricField;
    private JTextField courseField;

    private JCheckBox[] skillBoxes;
    private JCheckBox[] interestBoxes;

    private final Color NAVY = new Color(24, 45, 85);
    private final Color BLUE = new Color(45, 105, 190);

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

    public MyProfilePage(User user) {

        this.user = user;

        setTitle("WORKLAH! - My Profile");
        setSize(650, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(
            new BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        );
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );
        mainPanel.setBackground(Color.WHITE);

        // TITLE
        JLabel heading = new JLabel("My Profile");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(NAVY);

        JLabel description = new JLabel(
            "View and update your student information."
        );

        mainPanel.add(heading);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(description);
        mainPanel.add(Box.createVerticalStrut(20));

        // PERSONAL INFORMATION
        JPanel formPanel = new JPanel(
            new GridLayout(4, 2, 12, 15)
        );
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Personal Information"
            )
        );

        nameField = new JTextField();
        emailField = new JTextField();
        matricField = new JTextField();
        courseField = new JTextField();

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Matric Number:"));
        formPanel.add(matricField);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseField);

        formPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 180)
        );

        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // CREATE SKILL CHECKBOXES
        skillBoxes = createCheckboxes(SKILLS);

        // CREATE INTEREST CHECKBOXES
        interestBoxes = createCheckboxes(INTERESTS);

        // SKILLS PANEL
        JPanel skillsPanel = createSelectionPanel(
            "Skills",
            "Select all skills that you have:",
            skillBoxes
        );

        mainPanel.add(skillsPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // INTERESTS PANEL
        JPanel interestsPanel = createSelectionPanel(
            "Interests",
            "Select all areas that interest you:",
            interestBoxes
        );

        mainPanel.add(interestsPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // BUTTONS
        JButton updateButton = new JButton("UPDATE PROFILE");
        JButton closeButton = new JButton("CLOSE");

        updateButton.setBackground(BLUE);
        updateButton.setForeground(Color.WHITE);
        updateButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        updateButton.setFocusPainted(false);

        closeButton.setBackground(NAVY);
        closeButton.setForeground(Color.WHITE);
        closeButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        closeButton.setFocusPainted(false);

        updateButton.setPreferredSize(
            new Dimension(180, 40)
        );

        closeButton.setPreferredSize(
            new Dimension(120, 40)
        );

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 10)
        );
        buttonPanel.setBackground(Color.WHITE);

        buttonPanel.add(updateButton);
        buttonPanel.add(closeButton);

        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(buttonPanel);

        // SCROLL PANE
        JScrollPane scrollPane = new JScrollPane(mainPanel);

        scrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane);

        // BUTTON ACTIONS
        updateButton.addActionListener(
            e -> updateProfile()
        );

        closeButton.addActionListener(
            e -> dispose()
        );

        // LOAD EXISTING PROFILE
        loadProfile();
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

        JPanel panel = new JPanel(
            new BorderLayout(5, 8)
        );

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
        guide.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );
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

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    // GET SELECTED CHECKBOX VALUES
    private String getSelectedValues(JCheckBox[] boxes) {

        List<String> selected = new ArrayList<>();

        for (JCheckBox box : boxes) {

            if (box.isSelected()) {
                selected.add(box.getText());
            }
        }

        return String.join(", ", selected);
    }

    // LOAD SAVED VALUES INTO CHECKBOXES
    private void setSelectedValues(
        JCheckBox[] boxes,
        String savedValues
    ) {

        if (savedValues == null || savedValues.trim().isEmpty()) {
            return;
        }

        String[] values = savedValues.split(",");

        for (String value : values) {

            String savedValue = value.trim();

            for (JCheckBox box : boxes) {

                if (box.getText().equalsIgnoreCase(savedValue)) {
                    box.setSelected(true);
                }
            }
        }
    }

    // LOAD PROFILE FROM DATABASE
    private void loadProfile() {

        String sql =
            "SELECT u.full_name, u.email, sp.matric_no, sp.course, " +
            "sp.skills, sp.interests " +
            "FROM users u " +
            "JOIN student_profiles sp ON u.user_id = sp.user_id " +
            "WHERE u.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    nameField.setText(rs.getString("full_name"));
                    emailField.setText(rs.getString("email"));
                    matricField.setText(rs.getString("matric_no"));
                    courseField.setText(rs.getString("course"));

                    // LOAD PREVIOUSLY SAVED SKILLS
                    setSelectedValues(
                        skillBoxes,
                        rs.getString("skills")
                    );

                    // LOAD PREVIOUSLY SAVED INTERESTS
                    setSelectedValues(
                        interestBoxes,
                        rs.getString("interests")
                    );

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Student profile not found."
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading profile: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // UPDATE PROFILE
    private void updateProfile() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String matric = matricField.getText().trim();
        String course = courseField.getText().trim();

        String skills = getSelectedValues(skillBoxes);
        String interests = getSelectedValues(interestBoxes);

        // VALIDATE REQUIRED FIELDS
        if (name.isEmpty() || email.isEmpty() ||
            matric.isEmpty() || course.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill in all required fields."
            );

            return;
        }

        // VALIDATE EMAIL
        if (!email.matches(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid email address."
            );

            emailField.requestFocus();
            return;
        }

        // VALIDATE SKILLS
        if (skills.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one skill."
            );

            return;
        }

        // VALIDATE INTERESTS
        if (interests.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select at least one interest."
            );

            return;
        }

        String updateUser =
            "UPDATE users SET full_name = ?, email = ? " +
            "WHERE user_id = ?";

        String updateStudent =
            "UPDATE student_profiles SET matric_no = ?, course = ?, " +
            "skills = ?, interests = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (
                PreparedStatement userPst =
                    con.prepareStatement(updateUser);

                PreparedStatement studentPst =
                    con.prepareStatement(updateStudent)
            ) {

                userPst.setString(1, name);
                userPst.setString(2, email);
                userPst.setInt(3, user.getUserId());

                userPst.executeUpdate();

                studentPst.setString(1, matric);
                studentPst.setString(2, course);
                studentPst.setString(3, skills);
                studentPst.setString(4, interests);
                studentPst.setInt(5, user.getUserId());

                studentPst.executeUpdate();

                con.commit();

                user.setFullName(name);
                user.setEmail(email);

                JOptionPane.showMessageDialog(
                    this,
                    "Your profile has been updated successfully!"
                );

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error updating profile: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
