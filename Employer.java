
package model;

public class Employer extends User {

    // Attributes
    private int employerId;
    private String companyName;
    private String companyAddress;
    private String phoneNumber;
    private boolean verified;

    // Default constructor
    public Employer() {
    }

    // Parameterized constructor
    public Employer(int userId, String fullName,
                    String email, String password,
                    boolean active, int employerId,
                    String companyName, String companyAddress,
                    String phoneNumber, boolean verified) {

        super(userId, fullName, email, password,
              "EMPLOYER", active);

        this.employerId = employerId;
        this.companyName = companyName;
        this.companyAddress = companyAddress;
        this.phoneNumber = phoneNumber;
        this.verified = verified;
    }

    // Getters and Setters
    public int getEmployerId() {
        return employerId;
    }

    public void setEmployerId(int employerId) {
        this.employerId = employerId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
}
