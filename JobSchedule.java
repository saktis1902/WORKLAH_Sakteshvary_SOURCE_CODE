
package model;

import java.sql.Time;

public class JobSchedule {

    private int scheduleId;
    private int jobId;
    private String workingDay;
    private Time startTime;
    private Time endTime;

    // Default constructor
    public JobSchedule() {
    }

    // Parameterized constructor
    public JobSchedule(int scheduleId, int jobId, String workingDay,
                       Time startTime, Time endTime) {
        this.scheduleId = scheduleId;
        this.jobId = jobId;
        this.workingDay = workingDay;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getWorkingDay() {
        return workingDay;
    }

    public void setWorkingDay(String workingDay) {
        this.workingDay = workingDay;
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
