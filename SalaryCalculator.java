
package utils;

public class SalaryCalculator {

    // Calculate weekly salary
    public static double calculateWeeklySalary(
            double hourlyRate,
            double hoursPerDay,
            int daysPerWeek) {

        return hourlyRate * hoursPerDay * daysPerWeek;
    }

    // Calculate estimated monthly salary
    public static double calculateMonthlySalary(
            double hourlyRate,
            double hoursPerDay,
            int daysPerWeek) {

        double weeklySalary = calculateWeeklySalary(
                hourlyRate,
                hoursPerDay,
                daysPerWeek
        );

        return weeklySalary * 4;
    }

    // Calculate estimated yearly salary
    public static double calculateYearlySalary(
            double hourlyRate,
            double hoursPerDay,
            int daysPerWeek) {

        double monthlySalary = calculateMonthlySalary(
                hourlyRate,
                hoursPerDay,
                daysPerWeek
        );

        return monthlySalary * 12;
    }
}
