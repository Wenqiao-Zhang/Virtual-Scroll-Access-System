package usermanagement;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;

public class UserDeleteBlackBoxTest {
    
    private static final Path USERS_FILE = Paths.get("user.json");
    private String beforeEachContents; // to save what's existing
    private UserService service;
    
    @BeforeEach
    void setUp() throws Exception {
        Path parent = USERS_FILE.getParent();
        if (parent != null) { Files.createDirectories(parent); }
        beforeEachContents = Files.exists(USERS_FILE) ? Files.readString(USERS_FILE) : "[]";
        Files.writeString(USERS_FILE, "[]");   // isolate tests
        service = new UserService();                // fresh instance of public API
        
        // seed a user to operate on
        service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite food?", "Cheese", "0123456789");
    }
    
    @AfterEach
    void tearDown() throws Exception {
        Files.writeString(USERS_FILE, beforeEachContents); // put back old content
    }
    
    // UM-DEL-001
    @Test
    void UM_DEL_001_delete_existing_user_succeeds_and_blocks_login() {
        boolean ok = service.deleteUser("jerry");
        assertTrue(ok, "Deleting an existing user should return true");
        assertNull(service.loginUser("jerry", "Abc12345"), "Deleted user must not be able to log in");
    }
    
    // UM-DEL-002
    @Test
    void UM_DEL_002_delete_unknown_user_is_rejected() {
        boolean ok = service.deleteUser("ghost");
        assertFalse(ok, "Deleting an unknown user should return false");
        assertNotNull(service.loginUser("jerry", "Abc12345"), "Existing user should be unaffected");
    }
    
    // UM-DEL-003
    @Test
    void UM_DEL_003_blank_username_is_rejected() {
        boolean ok = service.deleteUser("");
        assertFalse(ok, "Blank username should be rejected");
        assertNotNull(service.loginUser("jerry", "Abc12345"));
    }
    
    // UM-DEL-004
    @Test
    void UM_DEL_004_admin_account_cannot_be_deleted() {
        service.registerUser("admin", "Admin#1234", "admin@ex.com", "Main Admin", "Pet?", "Dog", "00000000");
        service.setUserRole("admin", User.Role.ADMIN);
        assertFalse(service.deleteUser("admin"), "Admin account should not be deleted");
    }
    
    // UM-DEL-005
    @Test
    void UM_DEL_005_double_delete_returns_false() {
        assertTrue(service.deleteUser("jerry"), "First delete should succeed");
        assertFalse(service.deleteUser("jerry"), "Second delete should return false (no longer exists)");
    }
    
}