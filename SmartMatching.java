
package utils;

import java.util.List;
import java.util.Arrays;

import model.Student;
import model.Job;
import model.StudentAvailability;
import model.JobSchedule;

public class SmartMatching {

    // Store the individual calculation results
    public static class MatchBreakdown {

        private double skillsScore;
        private double interestsScore;
        private double scheduleScore;

        private double skillsContribution;
        private double interestsContribution;
        private double scheduleContribution;

        private double finalPercentage;

        public double getSkillsScore() {
            return skillsScore;
        }

        public double getInterestsScore() {
            return interestsScore;
        }

        public double getScheduleScore() {
            return scheduleScore;
        }

        public double getSkillsContribution() {
            return skillsContribution;
        }

        public double getInterestsContribution() {
            return interestsContribution;
        }

        public double getScheduleContribution() {
            return scheduleContribution;
        }

        public double getFinalPercentage() {
            return finalPercentage;
        }
    }

    // Calculate final job match percentage
    public static double calculateMatchPercentage(
            Student student,
            Job job,
            List<StudentAvailability> studentAvailability,
            List<JobSchedule> jobSchedules) {

        return calculateBreakdown(
                student,
                job,
                studentAvailability,
                jobSchedules
        ).getFinalPercentage();
    }

    // Calculate individual matching scores
    public static MatchBreakdown calculateBreakdown(
            Student student,
            Job job,
            List<StudentAvailability> studentAvailability,
            List<JobSchedule> jobSchedules) {

        MatchBreakdown result = new MatchBreakdown();

        double totalScore = 0;
        double totalWeight = 0;

        // 1. Skills Matching (40%)
        if (job.getRequiredSkills() != null
                && !job.getRequiredSkills().trim().isEmpty()) {

            result.skillsScore = calculateTextMatch(
                    student.getSkills(),
                    job.getRequiredSkills()
            );

            totalScore += result.skillsScore * 0.40;
            totalWeight += 0.40;
        }

        // 2. Interests Matching (20%)
        if (job.getRequiredInterests() != null
                && !job.getRequiredInterests().trim().isEmpty()) {

            result.interestsScore = calculateTextMatch(
                    student.getInterests(),
                    job.getRequiredInterests()
            );

            totalScore += result.interestsScore * 0.20;
            totalWeight += 0.20;
        }

        // 3. Schedule Matching (40%)
        if (jobSchedules != null && !jobSchedules.isEmpty()) {

            result.scheduleScore = calculateScheduleMatch(
                    studentAvailability,
                    jobSchedules
            );

            totalScore += result.scheduleScore * 0.40;
            totalWeight += 0.40;
        }

        // Normalize score if some criteria are not provided
        if (totalWeight == 0) {
            result.finalPercentage = 0;
            return result;
        }

        // Calculate each criterion's contribution
        if (job.getRequiredSkills() != null
                && !job.getRequiredSkills().trim().isEmpty()) {

            result.skillsContribution =
                    (result.skillsScore * 0.40 / totalWeight) * 100;
        }

        if (job.getRequiredInterests() != null
                && !job.getRequiredInterests().trim().isEmpty()) {

            result.interestsContribution =
                    (result.interestsScore * 0.20 / totalWeight) * 100;
        }

        if (jobSchedules != null && !jobSchedules.isEmpty()) {

            result.scheduleContribution =
                    (result.scheduleScore * 0.40 / totalWeight) * 100;
        }

        result.finalPercentage =
                Math.round((totalScore / totalWeight) * 10000.0) / 100.0;

        return result;
    }

    // Compare student skills/interests with job requirements
    private static double calculateTextMatch(
            String studentData,
            String jobRequirements) {

        if (studentData == null || studentData.trim().isEmpty()) {
            return 0;
        }

        List<String> studentItems = Arrays.asList(
                studentData.toLowerCase().split(",")
        );

        List<String> requiredItems = Arrays.asList(
                jobRequirements.toLowerCase().split(",")
        );

        int matched = 0;
        int total = 0;

        for (String required : requiredItems) {

            String item = required.trim();

            if (!item.isEmpty()) {
                total++;

                for (String studentItem : studentItems) {

                    if (studentItem.trim().equals(item)) {
                        matched++;
                        break;
                    }
                }
            }
        }

        if (total == 0) {
            return 0;
        }

        return (double) matched / total;
    }

    // Check student availability against job schedules
    private static double calculateScheduleMatch(
            List<StudentAvailability> studentAvailability,
            List<JobSchedule> jobSchedules) {

        if (studentAvailability == null
                || studentAvailability.isEmpty()) {
            return 0;
        }

        int matched = 0;

        for (JobSchedule jobSchedule : jobSchedules) {

            for (StudentAvailability availability : studentAvailability) {

                boolean sameDay = availability.getAvailableDay()
                        .equalsIgnoreCase(jobSchedule.getWorkingDay());

                boolean timeOverlap =
                        availability.getStartTime().before(
                                jobSchedule.getEndTime()
                        )
                        && availability.getEndTime().after(
                                jobSchedule.getStartTime()
                        );

                if (sameDay && timeOverlap) {
                    matched++;
                    break;
                }
            }
        }

        return (double) matched / jobSchedules.size();
    }
}
