
package model;

public class Admin extends User {

    // Default constructor
    public Admin() {
        super();
    }

    // Parameterized constructor
    public Admin(int userId, String fullName,
                 String email, String password,
                 boolean active) {

        super(userId, fullName, email, password,
              "ADMIN", active);
    }
}
