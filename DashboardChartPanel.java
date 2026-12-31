

package view;

import database.DashboardChartDAO;

import java.awt.GridLayout;
import java.awt.Dimension;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.BorderFactory;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;

public class DashboardChartPanel extends JPanel {

    public DashboardChartPanel() {

        setLayout(new GridLayout(2, 2, 15, 15));
        setBackground(new java.awt.Color(245, 248, 253));

        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        DashboardChartDAO dao = new DashboardChartDAO();

        // =================================
        // 1. APPLICATION STATISTICS
        // =================================

        DefaultPieDataset<String> pieDataset =
                new DefaultPieDataset<>();

        int pending = dao.getApplicationCount("PENDING");
        int accepted = dao.getApplicationCount("ACCEPTED");
        int rejected = dao.getApplicationCount("REJECTED");

        if (pending + accepted + rejected == 0) {
            pieDataset.setValue("No Applications Yet", 1);
        } else {
            pieDataset.setValue("Pending", pending);
            pieDataset.setValue("Accepted", accepted);
            pieDataset.setValue("Rejected", rejected);
        }

        JFreeChart pieChart = ChartFactory.createPieChart(
                "Application Statistics",
                pieDataset,
                true,
                true,
                false
        );

        // =================================
        // 2. JOB VACANCY STATISTICS
        // =================================

        DefaultCategoryDataset vacancyDataset =
                new DefaultCategoryDataset();

        vacancyDataset.addValue(
                dao.getTotalApprovedJobs(),
                "Jobs",
                "Approved"
        );

        vacancyDataset.addValue(
                dao.getTotalPendingJobs(),
                "Jobs",
                "Pending"
        );

        JFreeChart vacancyChart = ChartFactory.createBarChart(
                "Job Vacancy Statistics",
                "Approval Status",
                "Total Jobs",
                vacancyDataset
        );

        // =================================
        // 3. JOB CATEGORIES
        // =================================

        DefaultCategoryDataset categoryDataset =
                new DefaultCategoryDataset();

        Map<String, Integer> categories =
                dao.getJobsByCategory();

        for (Map.Entry<String, Integer> entry
                : categories.entrySet()) {

            categoryDataset.addValue(
                    entry.getValue(),
                    "Vacancies",
                    entry.getKey()
            );
        }

        JFreeChart categoryChart = ChartFactory.createBarChart(
                "Jobs by Category",
                "Job Category",
                "Total Vacancies",
                categoryDataset
        );

        // =================================
        // ADD CHARTS TO PANEL
        // =================================

        add(createChartPanel(pieChart));
        add(createChartPanel(vacancyChart));
        add(createChartPanel(categoryChart));
    }

    private ChartPanel createChartPanel(JFreeChart chart) {

        ChartPanel panel = new ChartPanel(chart);

        panel.setPreferredSize(new Dimension(380, 300));
        panel.setMouseWheelEnabled(true);

        return panel;
    }
}
