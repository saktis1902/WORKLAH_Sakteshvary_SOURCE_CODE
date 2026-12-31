
package view;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.JFrame;

public class ChartTest {

    public static void main(String[] args) {

        DefaultPieDataset dataset = new DefaultPieDataset();

        dataset.setValue("Pending", 5);
        dataset.setValue("Accepted", 10);
        dataset.setValue("Rejected", 3);

        JFreeChart chart = ChartFactory.createPieChart(
            "Application Statistics",
            dataset,
            true,
            true,
            false
        );

        JFrame frame = new JFrame("WORKLAH! Chart Test");

        frame.setContentPane(new ChartPanel(chart));
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
