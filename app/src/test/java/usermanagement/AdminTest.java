package usermanagement;

import scrollmanagement.ScrollManager;  
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
public class AdminTest {

    private UserService userService;
    private ScrollManager scrollManager;
    private Scanner scanner;

    @BeforeEach
    void setup() {
        // Initialize basic mock services
        userService = new UserService(); 
        scrollManager = new ScrollManager(); 
        scanner = new Scanner(System.in);
    }

    @Test
    @DisplayName("Admin panel denies access when spectator is null or unauthorized")
    void testAdminPanelAccessDenied() {
        // spectator is null, should print denied message
        assertDoesNotThrow(() -> {
            Admin.showAdminPanel(null, userService, scrollManager, scanner);
        });
    }

    @Test
    @DisplayName("View all users should print without throwing errors")
    void testViewAllUsersPrints() {
        // Prepare test users
        User u1 = new User("alice", "alice@e.com", "Alice", "pass1234", "Q1", "A1", "0400");
        User u2 = new User("bob", "bob@e.com", "Bob", "pass1234", "Q2", "A2", "0411");

        userService.registerUser(u1.getUsername(), "pass1234", u1.getEmail(),
                u1.getFullName(), "Q1", "A1", u1.getPhoneNumber());
        userService.registerUser(u2.getUsername(), "pass1234", u2.getEmail(),
                u2.getFullName(), "Q2", "A2", u2.getPhoneNumber());

        // Make sure it does not crash 
        assertDoesNotThrow(() -> {
            // call indirectly through reflection since original is private
            var method = Admin.class.getDeclaredMethod("viewAllUsers", UserService.class);
            method.setAccessible(true);
            method.invoke(null, userService);
        });
    }
}