
package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import model.User;
import database.DBConnection;

public class CompanyProfilePage extends JFrame {

    private User user;

    private JTextField companyNameField;
    private JTextField addressField;
    private JTextField phoneField;

    private JLabel verificationLabel;

    public CompanyProfilePage(User user) {

        this.user = user;

        setTitle("WORKLAH! - Company Profile");
        setSize(650, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 248, 253));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        // HEADING
        JLabel heading = new JLabel("Company Profile");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(24, 45, 85));

        JLabel subtitle = new JLabel(
                "View and update your company information."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setBackground(new Color(245, 248, 253));

        headingPanel.add(heading);
        headingPanel.add(subtitle);

        mainPanel.add(headingPanel, BorderLayout.NORTH);

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 8, 12, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // COMPANY NAME
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createLabel("Company Name"), gbc);

        companyNameField = new JTextField(25);
        gbc.gridx = 1;
        formPanel.add(companyNameField, gbc);

        // COMPANY ADDRESS
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(createLabel("Company Address"), gbc);

        addressField = new JTextField(25);
        gbc.gridx = 1;
        formPanel.add(addressField, gbc);

        // PHONE NUMBER
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(createLabel("Phone Number"), gbc);

        phoneField = new JTextField(25);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        // VERIFICATION STATUS
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(createLabel("Verification Status"), gbc);

        verificationLabel = new JLabel("Loading...");
        verificationLabel.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        gbc.gridx = 1;
        formPanel.add(verificationLabel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // BUTTONS
        JButton saveButton = new JButton("SAVE CHANGES");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        styleButton(saveButton, new Color(40, 150, 90));
        styleButton(refreshButton, new Color(45, 105, 190));
        styleButton(closeButton, new Color(100, 100, 100));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        buttonPanel.setBackground(new Color(245, 248, 253));

        buttonPanel.add(saveButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // BUTTON ACTIONS
        saveButton.addActionListener(e -> updateCompanyProfile());

        refreshButton.addActionListener(e -> loadCompanyProfile());

        closeButton.addActionListener(e -> dispose());

        // LOAD PROFILE
        loadCompanyProfile();
    }

    // CREATE LABEL
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(24, 45, 85));

        return label;
    }

    // STYLE BUTTON
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(135, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // LOAD COMPANY PROFILE
    private void loadCompanyProfile() {

        String sql =
                "SELECT company_name, company_address, phone_number, " +
                "is_verified FROM employer_profiles WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, user.getUserId());

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    companyNameField.setText(
                            rs.getString("company_name")
                    );

                    addressField.setText(
                            rs.getString("company_address")
                    );

                    phoneField.setText(
                            rs.getString("phone_number")
                    );

                    boolean verified = rs.getBoolean("is_verified");

                    if (verified) {

                        verificationLabel.setText("VERIFIED");
                        verificationLabel.setForeground(
                                new Color(40, 150, 90)
                        );

                    } else {

                        verificationLabel.setText("PENDING VERIFICATION");
                        verificationLabel.setForeground(
                                new Color(220, 140, 30)
                        );
                    }

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Company profile not found."
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading company profile: " + e.getMessage()
            );
        }
    }

    // UPDATE COMPANY PROFILE
    private void updateCompanyProfile() {

        String companyName = companyNameField.getText().trim();
        String companyAddress = addressField.getText().trim();
        String phoneNumber = phoneField.getText().trim();

        if (companyName.isEmpty()
                || companyAddress.isEmpty()
                || phoneNumber.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all company information."
            );

            return;
        }

        String sql =
                "UPDATE employer_profiles SET company_name = ?, " +
                "company_address = ?, phone_number = ? " +
                "WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, companyName);
            pst.setString(2, companyAddress);
            pst.setString(3, phoneNumber);
            pst.setInt(4, user.getUserId());

            int result = pst.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Company profile updated successfully!"
                );

                loadCompanyProfile();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to update company profile."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error updating company profile: " + e.getMessage()
            );
        }
    }
}
