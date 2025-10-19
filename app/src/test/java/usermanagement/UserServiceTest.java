package usermanagement;

// Testing tools
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

public class UserServiceTest {

    private UserService service;

    private FakeJsonManagement fakeStore;

    @BeforeEach
    void setUp() {
        fakeStore = new FakeJsonManagement();
        service = new UserService(fakeStore);
    }

    // Test 1: Register user successfully
    @Test
    void registerUser_success_savesUserWithHashedPassword() {
        String result = service.registerUser(
                "jerry",
                "Abc12345",
                "j@e.com",
                "Jerry Tom",
                "Favorite food?",
                "Cheese"
        );

        // Expect registerUser to return success
        assertThat(result).isEqualTo("SUCCESS");

        List<User> saved = fakeStore.readUsers();
        assertThat(saved).hasSize(1);

        User u = saved.get(0);
        assertThat(u.getUsername()).isEqualTo("jerry");
        assertThat(u.getEmail()).isEqualTo("j@e.com");
        assertThat(u.getFullName()).isEqualTo("Jerry Tom");

        // passwords must be hashed and not stored as plain text
        assertThat(u.getPasswordHash()).isNotEqualTo("Abc12345");
    }

    // Test 2: Invalid password (wrong length or not alphanumeric)
    @Test
    void registerUser_invalidPassword_returnsError() {
        String result = service.registerUser("bad", "123", "a@b.c", "Name", "Q", "A");
        assertThat(result).isEqualTo("ERROR_PASSWORD_INVALID");
    }

    // Test 3: Duplicate usernames
    @Test
    void registerUser_duplicateUsername_returnsError() {
        service.registerUser("dup", "Abc12345", "a@b.c", "Name", "Q", "A");
        String result = service.registerUser("dup", "Zz123456", "x@b.c", "Name2", "Q", "A");
        assertThat(result).isEqualTo("ERROR_USERNAME_EXISTS");
    }

    // Test 4: Login success and failure
    @Test
   void loginUser_correctAndWrongPassword() {
        service.registerUser("jerry", "Abc12345", "a@b.c", "Name", "Q", "A");

        // correct password returns real user
        User ok = service.loginUser("jerry", "Abc12345");
        assertThat(ok).isNotNull();

        // wrong password or username returns null
        assertThat(service.loginUser("jerry", "wrong")).isNull();
        assertThat(service.loginUser("tom", "Abc12345")).isNull();
    }

    // Test 5: Reset password works
    @Test
    void resetPasswordByUsername_changesPasswordHash() {
        service.registerUser("rpw", "Abc12345", "r@e.c", "Reset", "Q", "A");

        String res = service.resetPasswordByUsername("rpw", "Zz123456");
        assertThat(res).isEqualTo("SUCCESS");

        User updated = fakeStore.readUsers().get(0);
        assertThat(updated.getPasswordHash()).isNotEqualTo("Zz123456");
    }

    // Test 6: Email already exists
    @Test
    void sendEmailVerificationCode_emailAlreadyExists_returnsError() {
        service.registerUser("em", "Abc12345", "em@e.com", "Email", "Q", "A");

        String result = service.sendEmailVerificationCode("em@e.com");
        assertThat(result).isEqualTo("ERROR_EMAIL_EXISTS");
    }
}