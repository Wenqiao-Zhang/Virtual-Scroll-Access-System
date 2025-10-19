package usermanagement;

import java.util.List;

public class Admin extends User {
    public Admin(String username,
                 String email,
                 String fullName,
                 String phone,
                 String passwordHash, String phoneNumber, String securityQuestion, String securityAnswer) {
        super(username, email, fullName, passwordHash, phone, securityQuestion, securityAnswer);
        setRole(Role.ADMIN); 
    }

    // View a list of all users and their profiles
    public List<User> viewAllUsers(UserService userService) { 
        return userService.getAllUsers();
    }

    // Add other users

    // Delete other users


    // Make new admin and general users

    // View stats
    
    //such as the number of downloads/uploads for each scroll ever passed through the application

    // do we need to use interface??
}
