
package database;

public class CreateAdmin {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        boolean success = userDAO.createAdmin(
            "System Administrator",
            "admin@worklah.com",
            "ChangeThisAdminPassword123!"
        );

        if (success) {
            System.out.println("Admin account created successfully!");
        } else {
            System.out.println("Admin account creation failed!");
        }
    }
}
