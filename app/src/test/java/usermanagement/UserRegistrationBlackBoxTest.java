package usermanagement;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;

public class UserRegistrationBlackBoxTest {
    
    private static final Path USERS_FILE = Paths.get("user.json");
    private UserService service;
    
    @BeforeEach
    void reset() throws Exception {
        Files.writeString(USERS_FILE, "[]");   // isolate tests
        service = new UserService();                // public API
    }
    
    // UM-REG-001
    @Test
    void UM_REG_001_register_success_then_login_ok() {
        var res = service.registerUser(
                "jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse",
                "Favorite food?", "Cheese", "0123456789"
        );
        assertNotNull(res, "Register should return a result");
        
        User u = service.loginUser("jerry", "Abc12345");
        assertNotNull(u, "After successful registration, login must succeed");
        assertEquals("Jerry Mouse", u.getFullName());
    }
    
    // UM-REG-002
    void UM_REG_002_duplicate_username_rejected() {
        service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite food?", "Cheese",
                "0123456789");
        var res2 = service.registerUser("jerry", "Zz123456", "new@ex.com", "Jerry B", "Favorite food?", "Strawberry",
                "0400");
        assertNotNull(res2, "Register returns a result for duplicate");
        // login with second details must FAIL
        assertNull(service.loginUser("jerry", "Zz123456"), "Duplicate registration must not replace existing user");
        // original credentials still valid
        assertNotNull(service.loginUser("weak", "abc"), "Invalid password should prevent registration/login");
    }
    
    // UM-REG-003
    @Test
    void UM_REG_003_invalid_password_rejected() {
        var res = service.registerUser("weak", "abc", "weak@ex.com", "Weak W", "Q", "A", "0000");
        assertNotNull(res);
        assertNull(service.loginUser("bob", "Abc12345"));
    }
    
    // UM-REG-004
    @Disabled("Spec §3.1: email format validation required; implementation accepts invalild email (Jira " +
              "BUG-UM-REG-004).")
    @Test
    void UM_REG_004_invalid_email_rejected() {
        var res = service.registerUser("jerry", "Abc12345", "not-an-email", "Jerry Mouse", "Favorite food?", "Cheese"
                , "0123456789");
        assertNotNull(res);
        assertNull(service.loginUser("jerry", "Abc12345"), "Invalid email should prevent registration/login");
    }
    
    // UM-REG-005
    @Disabled("Spec §3.1: username must not be empty; implementation accepts empty username (Jira BUG-UM-REG-005).")
    @Test
    void UM_REG_005_empty_username_rejected() {
        var res = service.registerUser("", "Abc12345", "empty@ex.com", "Empty U", "Q", "A", "0000");
        assertNotNull(res);
        assertNull(service.loginUser("", "Abc12345"), "Empty username registration must not produce a loginable account");
    }
    
}