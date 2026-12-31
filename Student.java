
package model;

public class Student extends User {

    // Attributes
    private int studentId;
    private String matricNo;
    private String course;
    private String skills;
    private String interests;

    // Default constructor
    public Student() {
    }

    // Parameterized constructor
    public Student(int userId, String fullName,
                   String email, String password,
                   boolean active, int studentId,
                   String matricNo, String course,
                   String skills, String interests) {

        super(userId, fullName, email, password,
              "STUDENT", active);

        this.studentId = studentId;
        this.matricNo = matricNo;
        this.course = course;
        this.skills = skills;
        this.interests = interests;
    }

    // Getters and Setters
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getMatricNo() {
        return matricNo;
    }

    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getInterests() {
        return interests;
    }

    public void setInterests(String interests) {
        this.interests = interests;
    }
}
