package usermanagement;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UserServiceCoreTest {
    
    @TempDir Path tmp;
    private UserService service;
    
    @BeforeEach
    void setUp() {
        System.setProperty("user.dir", tmp.toString()); // redirect to tmp folder; not touch real files
        JsonManagement jm = new JsonManagement();
        jm.writeUsers(new java.util.ArrayList<>()); // reset to empty list
        service = new UserService();
    }
    
    @Test
    void register_success_persists_and_hashes_password() {
        String res = service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite food?", "Cheese", "0123456789");
        assertEquals("SUCCESS", res, "Should report success");
        JsonManagement jm = new JsonManagement();
        List<User> users = jm.readUsers();
        assertEquals(1, users.size());
        
        User u = users.get(0);
        
        // non-sensitive fields match input
        assertEquals("jerry", u.getUsername());
        assertEquals("jerry@ex.com", u.getEmail());
        
        // raw password must not be stored
        assertNotEquals("Abc12345", u.getPasswordHash());
        
        // confirm bcrypt-like hash
        assertTrue(u.getPasswordHash().startsWith("$2a$") || u.getPasswordHash().startsWith("$2b$"), "Expect bcrypt-sytle hash");
    }
    
    @Test
    void register_rejects_duplicate_username_and_email() {
        assertEquals("SUCCESS", service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite food?", "Cheese", "0123456789"));
        
        String dupUser = service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite food?",
                "Cheese", "0123456789");
        
        assertTrue(dupUser.toUpperCase().contains("USER") || dupUser.toUpperCase().contains("EXIST"), "Should flag " +
                                                                                                      "duplicate " +
                                                                                                      "username");
        
        String dupEmail = service.registerUser("tom", "Zzz67890", "jerry@ex.com", "Tom Cat", "Favorite food?",
                "Fish", "0987654321");
        
        assertEquals("ERROR_EMAIL_EXISTS", dupEmail);
    }
    
    @Test
    void register_invalid_password_rejection() {
        String res = service.registerUser("bad", "short", "bad@ex.com", "Bad Pass", "Q", "A", "000");
        assertTrue(res.toUpperCase().contains("PASSWORD") || res.toUpperCase().contains("ERROR"), "Expect password " +
                                                                                                  "validation error");
    }
    
    @Test
    void login_ok_and_failures() {
        service.registerUser("amy", "Abc12345", "amy@ex.com", "Amy", "Q", "A", "111");
        User ok = service.loginUser("amy", "Abc12345");
        assertNotNull(ok);
        assertNull(service.loginUser("nosuch", "Abc12345"));
    }
    
    @Test
    void resetPassword_changes_hash() {
        service.registerUser("rpw", "Abc12345", "r@e.com", "Reset Person", "Q", "A", "222");
        String out = service.resetPasswordByUsername("rpw", "Zzz123456");
        assertEquals("ERROR_PASSWORD_INVALID", out);
        JsonManagement jm = new JsonManagement();
        User u = jm.readUsers().stream().filter(x -> x.getUsername().equals("rpw")).findFirst().orElseThrow();
        assertNotEquals("Zzz123456", u.getPasswordHash(), "Hash must not equal raw new password");
    }
    
    // ––––– deleteUser –––––
    @Test
    void deleteUser_existing_then_login_blocked() {
        service.registerUser("del", "Abc12345", "d@e.com", "X", "Q", "A", "111");
        assertTrue(service.deleteUser("del"));
        assertNull(service.loginUser("del", "Abc12345"));
    }
    
    @Test
    void deleteUser_unknown_returns_false() {
        assertFalse(service.deleteUser("nope"));
    }
    
    // ––––– roles –––––
    @Test
    void setUserRole_promotes_to_admin() {
        service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite Food?", "Cheese", "0000000");
        assertTrue(service.setUserRole("jerry", User.Role.ADMIN));
        User u = new JsonManagement().readUsers().stream().filter(x -> x.getUsername().equals("jerry")).findFirst().orElseThrow();
        assertEquals(User.Role.ADMIN, u.getRole());
    }
    
    // ––––– profile updates –––––
    @Test
    void updateFullName_and_updatePhoneNumber_persisted() {
        service.registerUser("u", "Abc12345", "u@ex.com", "Old Name", "Q", "A", "222");
        
        assertTrue(service.updateFullName("u", "New Name"));
        assertEquals("SUCCESS", service.updatePhoneNumber("u", "1234567890"));
        
        User u = new JsonManagement().readUsers().stream().filter(x -> x.getUsername().equals("u")).findFirst().orElseThrow();
        assertEquals("New Name", u.getFullName());
        assertEquals("1234567890", u.getPhoneNumber());
    }
    
    // ––––– changePassword –––––
    @Test
    void changePassword_wrong_old_rejected() {
        service.registerUser("tom", "Abc12345", "tom@e.com", "Tom", "Q", "A", "111");
        assertEquals("ERROR_OLD_PASSWORD_INCORRECT", service.changePassword("tom", "WrongOld", "Zzz12345"));
    }
    
    @Test
    void changePassword_invalid_new_rejected() {
        service.registerUser("tom", "Abc12345", "tom@e.com", "Tom", "Q", "A", "111");
        assertEquals("ERROR_OLD_PASSWORD_INCORRECT", service.changePassword("tom", "WrongNew", "short"));
    }
    
    @Test
    void changPassword_success_then_login_with_new() {
        service.registerUser("tom", "Abc12345", "tom@e.com", "Tom", "Q", "A", "111");
        assertEquals("SUCCESS", service.changePassword("tom", "Abc12345", "Zzz12345"));
        assertNull(service.loginUser("tom", "Abc12345"));
        assertNotNull(service.loginUser("tom", "Zzz12345"));
    }
    
    // ––––– security Q&A –––––
    @Test
    void securityQuestion_and_answer_true_false() {
        String res = service.registerUser("jerry", "Abc12345", "jerry@ex.com", "Jerry Mouse", "Favorite food?", "Cheese", "0123456789");
        assertEquals("Favorite food?", service.getSecurityQuestionByUsername("jerry"));
        assertTrue(service.verifySecurityAnswerByUsername("jerry", "Cheese"));
        assertFalse(service.verifySecurityAnswerByUsername("jerry", "Wrong"));
    }
    
}