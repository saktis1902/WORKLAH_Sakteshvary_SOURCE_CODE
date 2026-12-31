
package model;

public class Job {

    // Attributes
    private int jobId;
    private int employerId;
    private String jobTitle;
    private String category;
    private String jobDescription;
    private String location;
    private double hourlyRate;
    private double hoursPerDay;
    private int daysPerWeek;
    private String requiredSkills;
    private String requiredInterests;
    private boolean active;
    private String approvalStatus;

    // Default constructor
    public Job() {
    }

    // Parameterized constructor
    public Job(int jobId, int employerId,
               String jobTitle, String category,
               String jobDescription, String location,
               double hourlyRate, double hoursPerDay,
               int daysPerWeek, String requiredSkills,
               String requiredInterests, boolean active,
               String approvalStatus) {

        this.jobId = jobId;
        this.employerId = employerId;
        this.jobTitle = jobTitle;
        this.category = category;
        this.jobDescription = jobDescription;
        this.location = location;
        this.hourlyRate = hourlyRate;
        this.hoursPerDay = hoursPerDay;
        this.daysPerWeek = daysPerWeek;
        this.requiredSkills = requiredSkills;
        this.requiredInterests = requiredInterests;
        this.active = active;
        this.approvalStatus = approvalStatus;
    }

    // Getters and Setters
    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getEmployerId() {
        return employerId;
    }

    public void setEmployerId(int employerId) {
        this.employerId = employerId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public double getHoursPerDay() {
        return hoursPerDay;
    }

    public void setHoursPerDay(double hoursPerDay) {
        this.hoursPerDay = hoursPerDay;
    }

    public int getDaysPerWeek() {
        return daysPerWeek;
    }

    public void setDaysPerWeek(int daysPerWeek) {
        this.daysPerWeek = daysPerWeek;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public String getRequiredInterests() {
        return requiredInterests;
    }

    public void setRequiredInterests(String requiredInterests) {
        this.requiredInterests = requiredInterests;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
}
