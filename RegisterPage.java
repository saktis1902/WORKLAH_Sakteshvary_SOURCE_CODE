
package view;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import database.UserDAO;

public class RegisterPage extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> accountType;

    // Student fields
    private JTextField matricField;
    private JTextField courseField;

    private JCheckBox[] skillBoxes;
    private JCheckBox[] interestBoxes;

    // Employer fields
    private JTextField companyNameField;
    private JTextField companyAddressField;
    private JTextField phoneField;

    private JPanel dynamicPanel;
    private CardLayout cardLayout;

    private final Color NAVY = new Color(24, 45, 85);
    private final Color BLUE = new Color(45, 105, 190);

    // Email validation
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );

    // Available skills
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

    // Available interests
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

    public RegisterPage() {

        setTitle("WORKLAH! - Registration");
        setSize(650, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();

        mainPanel.setLayout(
            new BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        );

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 40, 25, 40)
        );

        mainPanel.setBackground(Color.WHITE);

        // TITLE
        JLabel title = new JLabel("Create Your Account");

        title.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
            "Join WORKLAH! and explore new opportunities."
        );

        // ACCOUNT TYPE
        JLabel typeLabel = new JLabel("Register As");

        accountType = new JComboBox<>(
            new String[]{"STUDENT", "EMPLOYER"}
        );

        accountType.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        // COMMON FIELDS
        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();

        // STUDENT FIELDS
        matricField = new JTextField();
        courseField = new JTextField();

        skillBoxes = createCheckboxes(SKILLS);
        interestBoxes = createCheckboxes(INTERESTS);

        // EMPLOYER FIELDS
        companyNameField = new JTextField();
        companyAddressField = new JTextField();
        phoneField = new JTextField();

        // STUDENT PANEL
        JPanel studentPanel = new JPanel();

        studentPanel.setLayout(
            new BoxLayout(studentPanel, BoxLayout.Y_AXIS)
        );

        studentPanel.setBackground(Color.WHITE);

        addField(studentPanel, "Matric Number", matricField);
        addField(studentPanel, "Course", courseField);

        studentPanel.add(
            createSelectionPanel(
                "Skills",
                "Select all skills that you have:",
                skillBoxes
            )
        );

        studentPanel.add(Box.createVerticalStrut(12));

        studentPanel.add(
            createSelectionPanel(
                "Interests",
                "Select all areas that interest you:",
                interestBoxes
            )
        );

        // EMPLOYER PANEL
        JPanel employerPanel = new JPanel();

        employerPanel.setLayout(
            new BoxLayout(employerPanel, BoxLayout.Y_AXIS)
        );

        employerPanel.setBackground(Color.WHITE);

        addField(employerPanel, "Company Name", companyNameField);
        addField(employerPanel, "Company Address", companyAddressField);
        addField(employerPanel, "Phone Number", phoneField);

        // CARD LAYOUT
        cardLayout = new CardLayout();

        dynamicPanel = new JPanel(cardLayout);
        dynamicPanel.setBackground(Color.WHITE);

        dynamicPanel.add(studentPanel, "STUDENT");
        dynamicPanel.add(employerPanel, "EMPLOYER");

        // BUTTONS
        JButton registerButton = new JButton("REGISTER");
        JButton backButton = new JButton("BACK TO LOGIN");

        registerButton.setBackground(BLUE);
        registerButton.setForeground(Color.WHITE);

        registerButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        registerButton.setFocusPainted(false);

        backButton.setBackground(NAVY);
        backButton.setForeground(Color.WHITE);

        backButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        backButton.setFocusPainted(false);

        // ADD COMPONENTS
        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(8));

        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(20));

        mainPanel.add(typeLabel);
        mainPanel.add(Box.createVerticalStrut(5));

        mainPanel.add(accountType);
        mainPanel.add(Box.createVerticalStrut(15));

        addField(mainPanel, "Full Name", nameField);
        addField(mainPanel, "Email Address", emailField);

        // EMAIL GUIDE
        JLabel emailGuide = new JLabel(
            "Example: student@gmail.com"
        );

        emailGuide.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );

        emailGuide.setForeground(Color.GRAY);
        emailGuide.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(emailGuide);
        mainPanel.add(Box.createVerticalStrut(12));

        // PASSWORD FIELD
        addField(mainPanel, "Password", passwordField);

        // PASSWORD GUIDE
        JLabel passwordGuide = new JLabel(
            "<html>Password must contain 8+ characters, " +
            "uppercase, lowercase, number and special character.</html>"
        );

        passwordGuide.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );

        passwordGuide.setForeground(Color.GRAY);
        passwordGuide.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(passwordGuide);

        mainPanel.add(Box.createVerticalStrut(12));

        mainPanel.add(dynamicPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        mainPanel.add(registerButton);
        mainPanel.add(Box.createVerticalStrut(10));

        mainPanel.add(backButton);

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

        // CHANGE REGISTRATION FORM
        accountType.addActionListener(e -> {

            String selectedType =
                accountType.getSelectedItem().toString();

            cardLayout.show(dynamicPanel, selectedType);

            if (selectedType.equals("STUDENT")) {

                setTitle("WORKLAH! - Student Registration");

            } else {

                setTitle("WORKLAH! - Employer Registration");
            }

            revalidate();
            repaint();
        });

        // REGISTER BUTTON
        registerButton.addActionListener(
            e -> registerAccount()
        );

        // BACK BUTTON
        backButton.addActionListener(e -> {

            new LoginPage().setVisible(true);
            dispose();
        });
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

    // ADD LABEL AND TEXT FIELD
    private void addField(
        JPanel panel,
        String labelText,
        JTextField field
    ) {

        JPanel fieldPanel = new JPanel();

        fieldPanel.setLayout(
            new BoxLayout(fieldPanel, BoxLayout.Y_AXIS)
        );

        fieldPanel.setBackground(Color.WHITE);

        JLabel label = new JLabel(labelText);

        label.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 30)
        );

        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(5));
        fieldPanel.add(field);
        fieldPanel.add(Box.createVerticalStrut(10));

        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(fieldPanel);
    }

    // REGISTER ACCOUNT
    private void registerAccount() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        String password =
            new String(passwordField.getPassword());

        String selectedType =
            accountType.getSelectedItem().toString();

        // CHECK COMMON FIELDS
        if (name.isEmpty() || email.isEmpty()
            || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please complete your name, email and password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // CHECK EMAIL FORMAT
        if (!EMAIL_PATTERN.matcher(email).matches()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid email address.\n" +
                "Example: student@gmail.com",
                "Invalid Email",
                JOptionPane.WARNING_MESSAGE
            );

            emailField.requestFocus();
            return;
        }

        // CHECK PASSWORD CHARACTERISTICS
        if (password.length() < 8 ||
            !password.matches(".*[A-Z].*") ||
            !password.matches(".*[a-z].*") ||
            !password.matches(".*[0-9].*") ||
            !password.matches(".*[^A-Za-z0-9].*")) {

            JOptionPane.showMessageDialog(
                this,
                "Password must contain:\n" +
                "- At least 8 characters\n" +
                "- At least one uppercase letter\n" +
                "- At least one lowercase letter\n" +
                "- At least one number\n" +
                "- At least one special character",
                "Invalid Password",
                JOptionPane.WARNING_MESSAGE
            );

            passwordField.requestFocus();
            return;
        }

        UserDAO userDAO = new UserDAO();

        boolean registered = false;

        // STUDENT REGISTRATION
        if (selectedType.equals("STUDENT")) {

            String matric = matricField.getText().trim();
            String course = courseField.getText().trim();

            String skills = getSelectedValues(skillBoxes);
            String interests = getSelectedValues(interestBoxes);

            if (matric.isEmpty() || course.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter your matric number and course.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // CHECK SKILLS
            if (skills.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please select at least one skill.",
                    "Skills Required",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // CHECK INTERESTS
            if (interests.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please select at least one interest.",
                    "Interests Required",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            registered = userDAO.registerStudent(
                name,
                email,
                password,
                matric,
                course,
                skills,
                interests
            );
        }

        // EMPLOYER REGISTRATION
        else if (selectedType.equals("EMPLOYER")) {

            String companyName =
                companyNameField.getText().trim();

            String companyAddress =
                companyAddressField.getText().trim();

            String phone =
                phoneField.getText().trim();

            if (companyName.isEmpty()
                || companyAddress.isEmpty()
                || phone.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please complete all company details.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            registered = userDAO.registerEmployer(
                name,
                email,
                password,
                companyName,
                companyAddress,
                phone
            );
        }

        // REGISTRATION RESULT
        if (registered) {

            String message;

            if (selectedType.equals("STUDENT")) {

                message =
                    "Student registration successful!\n" +
                    "You can now log in.";

            } else {

                message =
                    "Employer registration successful!\n" +
                    "Your account is waiting for admin verification.";
            }

            JOptionPane.showMessageDialog(
                this,
                message,
                "Registration Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

            new LoginPage().setVisible(true);
            dispose();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Registration failed.\n" +
                "Please check your details or email.\n" +
                "The email may already be registered.",
                "Registration Failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new RegisterPage().setVisible(true);
        });
    }
}

