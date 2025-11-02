package usermanagement;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    void constructor_sets_defaults_and_getters_return_values() {
        User u = new User(
                "jerry",
                "jerry@ex.com",
                "Jerry Mouse",
                "Abc12345",
                "0123456789",
                "Favorite food?",
                "Cheese"
        );

        // defaults from constructor
        assertEquals(User.Role.GENERAL, u.getRole());
        assertFalse(u.isVerified());

        // getters
        assertEquals("jerry", u.getUsername());
        assertEquals("jerry@ex.com", u.getEmail());
        assertEquals("Jerry Mouse", u.getFullName());
        assertEquals("Abc12345", u.getPasswordHash());
        assertEquals("0123456789", u.getPhoneNumber());
        assertEquals("Favorite food?", u.getSecurityQuestion());
        assertEquals("Cheese", u.getSecurityAnswer());
    }

    @Test
    void setters_update_fields_and_flags() {
        User u = new User("a", "a@ex.com", "A", "hash5555", "1", "Q", "A");

        // setters
        u.setUsername("b");
        u.setEmail("b@ex.com");
        u.setFullName("B");
        u.setPasswordHash("12345Hash");
        u.setPhoneNumber("123456789");
        u.setSecurityQuestion("NewQ");
        u.setSecurityAnswer("NewA");
        u.setVerified(true);
        u.setRole(User.Role.ADMIN);

        // verify updates
        assertEquals("b", u.getUsername());
        assertEquals("b@ex.com", u.getEmail());
        assertEquals("B", u.getFullName());
        assertEquals("12345Hash", u.getPasswordHash());
        assertEquals("123456789", u.getPhoneNumber());
        assertEquals("NewQ", u.getSecurityQuestion());
        assertEquals("NewA", u.getSecurityAnswer());
        assertTrue(u.isVerified());
        assertEquals(User.Role.ADMIN, u.getRole());
    }

    @Test
    void displayLabel_uses_fullName_when_present_and_shows_role() {
        User u = new User(
                "jerry",
                "jerry@ex.com",
                "Jerry Mouse",
                "Abc12345",
                "0123456789",
                "Favorite food?",
                "Cheese"
        );
        u.setRole(User.Role.ADMIN);
        String label = u.displayLabel();
        assertTrue(label.contains("Jerry Mouse"));
        assertTrue(label.contains("ADMIN"));
    }

    @Test
    void displayLabel_falls_back_to_username_when_fullName_blank_or_null() {
        User u = new User(
                "jerry",
                "jerry@ex.com",
                "",
                "Abc12345",
                "0123456789",
                "Favorite food?",
                "Cheese"
        );
        assertEquals("jerry (GENERAL)", u.displayLabel());
        u.setFullName(null);
        assertEquals("jerry (GENERAL)", u.displayLabel());
    }

    @Test
    void setRole_null_falls_back_to_GENERAL() {
        User u = new User(
                "jerry",
                "jerry@ex.com",
                "J",
                "Abc12345",
                "0123456789",
                "Favorite food?",
                "Cheese"
        );
        u.setRole(null);
        assertEquals(User.Role.GENERAL, u.getRole());
    }

}