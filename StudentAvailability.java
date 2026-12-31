
package model;

import java.sql.Time;

public class StudentAvailability {

    private int availabilityId;
    private int studentId;
    private String availableDay;
    private Time startTime;
    private Time endTime;

    // Default constructor
    public StudentAvailability() {
    }

    // Parameterized constructor
    public StudentAvailability(int availabilityId, int studentId,
                               String availableDay, Time startTime,
                               Time endTime) {
        this.availabilityId = availabilityId;
        this.studentId = studentId;
        this.availableDay = availableDay;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getAvailabilityId() {
        return availabilityId;
    }

    public void setAvailabilityId(int availabilityId) {
        this.availabilityId = availabilityId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getAvailableDay() {
        return availableDay;
    }

    public void setAvailableDay(String availableDay) {
        this.availableDay = availableDay;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }
}
