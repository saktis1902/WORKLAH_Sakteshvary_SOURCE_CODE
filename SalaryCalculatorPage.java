
package view;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

import model.User;
import utils.SalaryCalculator;

public class SalaryCalculatorPage extends JFrame {

    private User user;

    private JTextField rateField;
    private JTextField hoursField;
    private JTextField daysField;

    private JLabel weeklyResult;
    private JLabel monthlyResult;
    private JLabel yearlyResult;

    private DecimalFormat df = new DecimalFormat("0.00");

    public SalaryCalculatorPage(User user) {
        this.user = user;

        setTitle("WORKLAH! - Salary Calculator");
        setSize(650, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel heading = new JLabel("Salary Calculator");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(30, 60, 120));

        JLabel description = new JLabel(
            "Calculate your estimated part-time job earnings."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setBackground(Color.WHITE);
        headingPanel.add(heading);
        headingPanel.add(description);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 15, 18));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(
            BorderFactory.createTitledBorder("Enter Job Details")
        );

        rateField = new JTextField();
        hoursField = new JTextField();
        daysField = new JTextField();

        inputPanel.add(new JLabel("Hourly Rate (RM):"));
        inputPanel.add(rateField);

        inputPanel.add(new JLabel("Hours Per Day:"));
        inputPanel.add(hoursField);

        inputPanel.add(new JLabel("Days Per Week:"));
        inputPanel.add(daysField);

        JButton calculateButton = new JButton("CALCULATE SALARY");
        JButton clearButton = new JButton("CLEAR");
        JButton closeButton = new JButton("CLOSE");

        calculateButton.setBackground(new Color(40, 100, 180));
        calculateButton.setForeground(Color.WHITE);

        clearButton.setBackground(new Color(100, 100, 100));
        clearButton.setForeground(Color.WHITE);

        closeButton.setBackground(Color.GRAY);
        closeButton.setForeground(Color.WHITE);

        JButton[] buttons = {
            calculateButton, clearButton, closeButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(150, 38));
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        JPanel resultPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        resultPanel.setBackground(new Color(240, 245, 255));
        resultPanel.setBorder(
            BorderFactory.createTitledBorder("Estimated Earnings")
        );

        weeklyResult = createResultLabel("Weekly Salary: RM 0.00");
        monthlyResult = createResultLabel("Monthly Salary: RM 0.00");
        yearlyResult = createResultLabel("Yearly Salary: RM 0.00");

        resultPanel.add(weeklyResult);
        resultPanel.add(monthlyResult);
        resultPanel.add(yearlyResult);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(resultPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(headingPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        calculateButton.addActionListener(e -> calculateSalary());

        clearButton.addActionListener(e -> clearFields());

        closeButton.addActionListener(e -> dispose());
    }

    private JLabel createResultLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 17));
        label.setForeground(new Color(30, 60, 120));

        return label;
    }

    private void calculateSalary() {

        try {

            double hourlyRate = Double.parseDouble(
                rateField.getText().trim()
            );

            int hoursPerDay = Integer.parseInt(
                hoursField.getText().trim()
            );

            int daysPerWeek = Integer.parseInt(
                daysField.getText().trim()
            );

            if (hourlyRate <= 0 || hoursPerDay <= 0 ||
                daysPerWeek <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter values greater than zero."
                );
                return;
            }

            if (hoursPerDay > 24 || daysPerWeek > 7) {
                JOptionPane.showMessageDialog(
                    this,
                    "Hours per day cannot exceed 24 and days per week cannot exceed 7."
                );
                return;
            }

            double weekly = SalaryCalculator.calculateWeeklySalary(
                hourlyRate, hoursPerDay, daysPerWeek
            );

            double monthly = SalaryCalculator.calculateMonthlySalary(
                hourlyRate, hoursPerDay, daysPerWeek
            );

            double yearly = monthly * 12;

            weeklyResult.setText(
                "Weekly Salary: RM " + df.format(weekly)
            );

            monthlyResult.setText(
                "Monthly Salary: RM " + df.format(monthly)
            );

            yearlyResult.setText(
                "Yearly Salary: RM " + df.format(yearly)
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numbers in all fields."
            );
        }
    }

    private void clearFields() {

        rateField.setText("");
        hoursField.setText("");
        daysField.setText("");

        weeklyResult.setText("Weekly Salary: RM 0.00");
        monthlyResult.setText("Monthly Salary: RM 0.00");
        yearlyResult.setText("Yearly Salary: RM 0.00");
    }
}
