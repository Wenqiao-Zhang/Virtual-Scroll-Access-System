package usermanagement;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;

/**
 * Black-box tests for specification §3.1 USER MANAGEMENT Login.
 */
public class UserLoginBlackBoxTest {
    
    private static final Path USERS_FILE = Paths.get("user.json"); // app's simple datastore file
    private UserService service; // public API
    
    @BeforeEach
    void reset() throws Exception {
        Files.writeString(USERS_FILE, "[]"); // start with clean database to avoid tests conflicts
        service = new UserService(); // fresh new user per test
        var registerResult = service.registerUser(
                "jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite Food?",
                "Cheese", "0123456789");
        System.out.println("[SETUP] registerUser —> " + registerResult); // CL_PRINT
    }
    
    // UM-LOGIN-001
    @Test
    void UM_LOGIN_001_login_success() {
        User u = service.loginUser("jerry", "Abc12345");
        System.out.println("[DEBUG] success login —> " + u); // CL_PRINT
        assertNotNull(u, "ERROR: Expected successful authentication for valid credentials");
        assertEquals("Jerry Mouse", u.getFullName());
    }
    
    // UM-LOGIN-002
    @Test
    void UM_LOGIN_002_login_wrong_password_rejected() {
        User u = service.loginUser("jerry", "Wrong000");
        System.out.println("[DEBUG] wrong password —> " + u); // CL_PRINT
        assertNull(u, "ERROR: Wrong password must not authenticate");
    }
    
    // UM-LOGIN-003
    @Test
    void UM_LOGIN_003_login_unknown_username_rejected() {
        User u = service.loginUser("ghost", "Abc12345");
        assertNull(u, "ERROR: Unknown username must not authenticate");
    }
    
    // UM-LOGIN-004
    @Test
    void UM_LOGIN_004_login_empty_username_rejected() {
        User u = service.loginUser("", "Abc12345");
        assertNull(u, "ERROR: Empty username should be rejected");
    }
    
    // UM-LOGIN-005
    @Test
    void UM_LOGIN_005_login_empty_password_rejected() {
        User u = service.loginUser("jerry", "");
        assertNull(u, "ERROR: Empty password should be rejected");
    }
}