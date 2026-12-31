
package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.regex.Pattern;

import database.UserDAO;
import model.User;

public class LoginPage extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final Color NAVY = new Color(24, 45, 85);
    private final Color BLUE = new Color(45, 105, 190);
    private final Color LIGHT = new Color(245, 248, 253);
    private final Color TEXT = new Color(55, 65, 81);

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public LoginPage() {

        setTitle("WORKLAH! - Login");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(LIGHT);

        // LEFT PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(NAVY);
        leftPanel.setLayout(
                new BoxLayout(leftPanel, BoxLayout.Y_AXIS)
        );
        leftPanel.setBorder(
                new EmptyBorder(90, 45, 50, 35)
        );

        JLabel logo = new JLabel("WORKLAH!");
        logo.setFont(new Font("Arial", Font.BOLD, 38));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel welcome = new JLabel(
                "<html>Find Your<br>Perfect Part-Time Job.</html>"
        );
        welcome.setFont(new Font("Arial", Font.BOLD, 29));
        welcome.setForeground(Color.WHITE);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "<html>Study. Work. Earn. Repeat.<br>"
                + "Your campus life just got more productive!</html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));
        description.setForeground(new Color(205, 215, 235));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(85));
        leftPanel.add(welcome);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(description);

        // RIGHT PANEL
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(LIGHT);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(
                new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                new EmptyBorder(40, 40, 40, 40)
        );
        formPanel.setPreferredSize(new Dimension(390, 440));

        JLabel title = new JLabel("Welcome Back!");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Login to your WORKLAH! account"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // EMAIL
        JLabel emailLabel = new JLabel("Email Address");
        styleLabel(emailLabel);

        emailField = new JTextField();
        styleField(emailField);
        emailField.setToolTipText("Example: student@gmail.com");

        JLabel emailGuide = new JLabel(
                "Enter a valid email (e.g. student@gmail.com)"
        );
        emailGuide.setFont(new Font("Arial", Font.PLAIN, 10));
        emailGuide.setForeground(Color.GRAY);
        emailGuide.setAlignmentX(Component.LEFT_ALIGNMENT);

        // PASSWORD
        JLabel passwordLabel = new JLabel("Password");
        styleLabel(passwordLabel);

        passwordField = new JPasswordField();
        styleField(passwordField);

        // LOGIN BUTTON
        JButton loginButton = new JButton("LOGIN");
        styleButton(loginButton, BLUE);

        // REGISTER BUTTON
        JButton registerButton = new JButton("CREATE AN ACCOUNT");
        styleButton(registerButton, NAVY);

        // ADD COMPONENTS
        formPanel.add(title);
        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(subtitle);
        formPanel.add(Box.createVerticalStrut(30));

        formPanel.add(emailLabel);
        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(emailGuide);
        formPanel.add(Box.createVerticalStrut(18));

        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(8));

        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(25));

        formPanel.add(loginButton);
        formPanel.add(Box.createVerticalStrut(13));

        formPanel.add(registerButton);

        rightPanel.add(formPanel);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);

        // LOGIN BUTTON ACTION
        loginButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                String email = emailField.getText().trim();

                String password = new String(
                        passwordField.getPassword()
                );

                // CHECK EMPTY FIELDS
                if (email.isEmpty() || password.isEmpty()) {

                    JOptionPane.showMessageDialog(
                            LoginPage.this,
                            "Please enter your email and password.",
                            "Missing Information",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                // CHECK EMAIL FORMAT
                if (!EMAIL_PATTERN.matcher(email).matches()) {

                    JOptionPane.showMessageDialog(
                            LoginPage.this,
                            "Please enter a valid email address.\n"
                            + "Example: student@gmail.com",
                            "Invalid Email Format",
                            JOptionPane.WARNING_MESSAGE
                    );

                    emailField.requestFocus();
                    return;
                }

                // AUTHENTICATE USER
                UserDAO userDAO = new UserDAO();

                User user = userDAO.login(email, password);

                // CHECK LOGIN RESULT
                if (user != null) {

                    String role = user.getRole();

                    // STUDENT LOGIN
                    if ("STUDENT".equalsIgnoreCase(role)) {

                        StudentDashboard dashboard =
                                new StudentDashboard(user);

                        dashboard.setVisible(true);
                        dispose();

                    }

                    // EMPLOYER LOGIN
                    else if ("EMPLOYER".equalsIgnoreCase(role)) {

                        EmployerDashboard dashboard =
                                new EmployerDashboard(user);

                        dashboard.setVisible(true);
                        dispose();

                    }

                    // ADMIN LOGIN
                    else if ("ADMIN".equalsIgnoreCase(role)) {

                        new AdminDashboard(user).setVisible(true);
                        dispose();

                    }

                    // INVALID ROLE
                    else {

                        JOptionPane.showMessageDialog(
                                LoginPage.this,
                                "Invalid user role.",
                                "Login Error",
                                JOptionPane.ERROR_MESSAGE
                        );

                    }

                } else {

                    JOptionPane.showMessageDialog(
                            LoginPage.this,
                            "Invalid email or password!\n"
                            + "Please check your login details.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                    );

                }
            }
        });

        // REGISTER BUTTON ACTION
        registerButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                RegisterPage registerPage =
                        new RegisterPage();

                registerPage.setVisible(true);
                dispose();

            }
        });

    }

    // LABEL DESIGN
    private void styleLabel(JLabel label) {

        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

    }

    // TEXT FIELD DESIGN
    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(new Color(248, 250, 253));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(215, 222, 235)
                        ),
                        new EmptyBorder(8, 12, 8, 12)
                )
        );

        field.setMaximumSize(new Dimension(310, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

    }

    // PASSWORD FIELD DESIGN
    private void styleField(JPasswordField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(new Color(248, 250, 253));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(215, 222, 235)
                        ),
                        new EmptyBorder(8, 12, 8, 12)
                )
        );

        field.setMaximumSize(new Dimension(310, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

    }

    // BUTTON DESIGN
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setMaximumSize(new Dimension(310, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginPage page = new LoginPage();
            page.setVisible(true);

        });

    }
}

