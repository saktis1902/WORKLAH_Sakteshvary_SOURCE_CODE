
package view;

import javax.swing.JFrame;

public class DashboardChartTest {

    public static void main(String[] args) {

        JFrame frame = new JFrame("WORKLAH! Dashboard Charts");

        frame.setContentPane(new DashboardChartPanel());

        frame.setSize(1100, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
