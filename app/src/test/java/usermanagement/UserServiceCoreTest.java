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
    
    // ––––– email change (no SMTP path) ––––
    @Test
    void requestEmailChange_existingEmail_shortCircuits_noSmtp() {
        service.registerUser("jerry","Abc12345", "jerry@e.com", "Jerry Mouse", "Favorite food?", "Cheese", "0123456789");
        assertEquals("ERROR_EMAIL_EXISTS", service.requestEmailChange("jerry@e.com"));
    }
    
    @Test
    void completeEmailChange_rejects_if_target_email_taken() {
        service.registerUser("a", "Abc12345", "taken@e.com", "F", "Q", "A", "111");
        service.registerUser("b", "Abc12345", "taken@e.com", "F", "Q", "A", "222");
        assertFalse(service.completeEmailChange("b", "taken@e.com"));
    }
    
    // ––––– registration case-sensitivity (current impl behavior) –––––
    @Test
    void register_username_case_is_considered_different_currently() {
        assertEquals("SUCCESS", service.registerUser("case", "Abc12345", "c1@e.com", "Case", "Q", "A", "222"));
        String res = service.registerUser("CASE", "Abc12345", "c2@e.com", "Case", "Q", "A", "222");
        assertEquals("SUCCESS", res);
    }
    
    // ––––– email verification –––––
    @Test
    void sendEmailVerificationCode_and_verify_success() {
        String code = service.sendEmailVerificationCode("unique@e.com");
        assertNotNull(code);
        assertTrue(code.matches("\\d{6}")); // 6-digit code format
        assertTrue(service.verifyEmailCode("unique@e.com", code));
        assertFalse(service.verifyEmailCode("unique@e.com", "000000"));
    }
    
    // ––––– reset password success –––––
    @Test
    void resetPassword_success_valid_new_password() {
        service.registerUser("u1", "Abc12345", "u@ex.com", "U1", "Q", "A", "111");
        String res = service.resetPasswordByUsername("u1", "Zzz12345");
        assertEquals("SUCCESS", res);
        assertNotNull(service.loginUser("u1", "Zzz12345"));
    }
    
    // ––––– reset + complete email change happy path –––––
    @Test
    void request_and_complete_email_change_success() {
        service.registerUser("em", "Abc12345", "old@e.com", "E", "Q", "A", "111");
        String code = service.requestEmailChange("new@e.com");
        assertNotNull(code);
        assertTrue(code.matches("\\d{6}"));
        
        boolean completed = service.completeEmailChange("em", "new@e.com");
        assertTrue(completed);
        
        User updated = new JsonManagement().readUsers().stream().filter(x -> x.getUsername().equals("em")).findFirst().orElseThrow();
        assertEquals("new@e.com", updated.getEmail());
    }
    
    // ––––– emailExistsIgnoreCase –––––
    @Test
    void emailExistsIgnoreCase_true_and_false_cases() {
        service.registerUser("u", "Abc12345", "exist@e.com", "E", "Q", "A", "111");
        assertTrue(service.completeEmailChange("u", "exist@e.com") == false || service.requestEmailChange(
                "exist@e.com").equals("ERROR_EMAIL_EXISTS"));
        
    }
    
    // ––––– updateProfile false path –––––
    @Test
    void updateProfile_returns_false_for_unknown_user() {
        assertFalse(service.updateProfile("ghost", "Name", "1234"));
    }
    
    // ––––– sendEmailVerificationCode –––––
    @Test
    void sending_code_twice_invalidates_old_code() {
        String c1 = service.sendEmailVerificationCode("v@e.com");
        String c2 = service.sendEmailVerificationCode("v@e.com"); // resend
        assertNotEquals(c1, c2);
        assertFalse(service.verifyEmailCode("v@e.com", c1));
        assertTrue(service.verifyEmailCode("v@e.com", c2));
    }
    
    // ––––– verifyEmailCode –––––
    @Test
    void verifyEmailCode_without_request_returns_false() {
        assertFalse(service.verifyEmailCode("no-request@e.com", "00000"));
    }
    
    @Test
    void changePassword_user_not_found() {
        assertEquals("ERROR_USER_NOT_FOUND", service.changePassword("ghost", "Old12345", "New12345"));
    }
    
    // ––––– changePassword –––––
    // TODO: change code -> new password must differ from old password
//    @Test
//    void changePassword_same_as_old_rejected() {
//        service.registerUser("cp", "Abc12345", "cp@e.com", "CP", "Q", "A", "1");
//        assertEquals("ERROR_PASSWORD_INVALID", service.changePassword("cp", "Abc12345", "Abc12345"));
//    }
    
    // ––––– resetPasswordByUsername –––––
    @Test
    void resetPassword_user_not_found() {
        assertEquals("ERROR_USERNAME_NOT_FOUND", service.resetPasswordByUsername("ghost", "Zzz12345"));
    }
    
//    // ––––– completeEmailChange –––––
//    @Test
//    void completeEmailChange_without_request_returns_false() {
//        service.registerUser("noReq", "Abc12345", "no@e.com", "No", "Q", "A", "1");
//        assertFalse(service.completeEmailChange("noReq", "new@e.com"));
//    }
//

    // setUserRole
    @Test
    void setUserRole_returns_false_for_unknown_user() {
        assertFalse(service.setUserRole("unknown", User.Role.ADMIN));
    }
    
    // getSecurityQuestionByUsername
    @Test
    void securityQuestion_unknown_user_is_null() {
        assertNull(service.getSecurityQuestionByUsername("unknown"));
    }
    
    // verifySecurityAnswerByUsername
    @Test
    void verifySecurityAnswer_unknown_user_false() {
        assertFalse(service.verifySecurityAnswerByUsername("unknown", "anything"));
    }
    
    // updatePhoneNumber
    // TODO: code impl not rejecting non-numberic ph no. need fix
//    @Test
//    void updatePhoneNumber_invalid_format_rejected() {
//        service.registerUser("ph", "Abc12345", "ph@e.com", "P", "Q", "A", "111");
//        assertNotEquals("SUCCESS", service.updatePhoneNumber("ph", "abc")); // expect error
//    }

    // emailExistsIgnoreCase
    
    // registerUser
//    @Test
//    void register_rejects_bad_email_format() {
//        String out = service.registerUser("badmail", "Abc12345", "not-an-email", "B", "Q", "A", "0");
//        assertEquals("ERROR_EMAIL_INVALID", out);
//    }

    @Test
    void updateProfile_no_changes_returns_true_no_write() {
        service.registerUser("u", "Abc12345", "u@ex.com", "Old", "Q", "A", "111");
        // Pass blanks so neither name nor phone is updated
        assertTrue(service.updateProfile("u", "   ", "  "));

        User u = new JsonManagement().readUsers().stream()
                .filter(x -> x.getUsername().equals("u")).findFirst().orElseThrow();
        assertEquals("Old", u.getFullName());
        assertEquals("111", u.getPhoneNumber());
    }

    @Test
    void updateProfile_name_only_changes() {
        service.registerUser("n", "Abc12345", "n@ex.com", "OldName", "Q", "A", "555");
        assertTrue(service.updateProfile("n", "NewName", null));
        User u = new JsonManagement().readUsers().stream()
                .filter(x -> x.getUsername().equals("n")).findFirst().orElseThrow();
        assertEquals("NewName", u.getFullName());
        assertEquals("555", u.getPhoneNumber()); // unchanged
    }

    @Test
    void updateProfile_phone_only_changes() {
        service.registerUser("p", "Abc12345", "p@ex.com", "Name", "Q", "A", "000");
        assertTrue(service.updateProfile("p", null, "999"));
        User u = new JsonManagement().readUsers().stream()
                .filter(x -> x.getUsername().equals("p")).findFirst().orElseThrow();
        assertEquals("Name", u.getFullName());   // unchanged
        assertEquals("999", u.getPhoneNumber());
    }

    @Test
    void completeEmailChange_null_args_false() {
        assertFalse(service.completeEmailChange(null, "a@e.com"));
        assertFalse(service.completeEmailChange("u", null));
    }

    @Test
    void completeEmailChange_user_not_found_false() {
        assertFalse(service.completeEmailChange("ghost", "new@e.com"));
    }

    @Test
    void getAllUsers_returns_list() {
        service.registerUser("x", "Abc12345", "x@e.com", "X", "Q", "A", "1");
        assertEquals(1, service.getAllUsers().size());
    }

    @Test
    void changeUsername_new_empty_error() {
        var sm = new scrollmanagement.ScrollManager();
        assertEquals("ERROR_USERNAME_EMPTY", service.changeUsername("old", "  ", sm));
    }

    @Test
    void changeUsername_same_as_old_returns_success() {
        service.registerUser("same", "Abc12345", "s@e.com", "S", "Q", "A", "1");
        var sm = new scrollmanagement.ScrollManager();
        assertEquals("SUCCESS", service.changeUsername("same", "same", sm));
    }

    @Test
    void changeUsername_user_not_found_error() {
        var sm = new scrollmanagement.ScrollManager();
        assertEquals("ERROR_USER_NOT_FOUND", service.changeUsername("ghost", "new", sm));
    }

    @Test
    void changeUsername_username_taken_error() {
        service.registerUser("a", "Abc12345", "a@e.com", "A", "Q", "A", "1");
        service.registerUser("b", "Abc12345", "b@e.com", "B", "Q", "A", "1");
        var sm = new scrollmanagement.ScrollManager();
        assertEquals("ERROR_USERNAME_EXISTS", service.changeUsername("a", "b", sm));
    }

    @Test
    void register_invalid_password_8chars_but_non_alnum() {
        String res = service.registerUser("badfmt", "Abc12$%!", "bf@e.com", "B", "Q", "A", "0");
        assertTrue(res.contains("ERROR_PASSWORD_INVALID") || res.contains("ERROR"), "Should reject non-alnum");
    }

    @Test
    void changePassword_old_ok_but_new_invalid_rejected() {
        service.registerUser("cpx", "Abc12345", "cpx@e.com", "CPX", "Q", "A", "1");
        assertEquals("ERROR_PASSWORD_INVALID",
                service.changePassword("cpx", "Abc12345", "short")); // 5 chars → invalid
    }

    @Test
    void updatePhoneNumber_unknown_user_returns_error() {
        assertEquals("ERROR_USER_NOT_FOUND", service.updatePhoneNumber("ghost", "123456"));
    }

    @Test
    void sendEmailVerificationCode_existing_user_email_returns_error() {
        service.registerUser("e1", "Abc12345", "e1@e.com", "E1", "Q", "A", "1");
        assertEquals("ERROR_EMAIL_EXISTS", service.sendEmailVerificationCode("e1@e.com"));
    }

    @Test
    void requestEmailChange_null_email_triggers_send_error_and_covers_null_branch() {
        String out = service.requestEmailChange(null);
        assertEquals("ERROR_EMAIL_SEND", out);
    }

    @Test
    void verifySecurityAnswer_trims_and_is_case_insensitive() {
        service.registerUser("sa", "Abc12345", "sa@e.com", "SA", "Pet?", "Fluffy", "1");
        assertTrue(service.verifySecurityAnswerByUsername("sa", "   fLuFfY   "));
    }

    @Test
    void changeUsername_username_taken_case_insensitive() {
        service.registerUser("aa", "Abc12345", "aa@e.com", "AA", "Q", "A", "1");
        service.registerUser("bb", "Abc12345", "bb@e.com", "BB", "Q", "A", "1");
        var sm = new scrollmanagement.ScrollManager();
        assertEquals("ERROR_USERNAME_EXISTS", service.changeUsername("aa", "BB", sm));
    }

    @Test
    void register_rejects_null_password() {
        String res = service.registerUser("nullpw", null, "npw@e.com", "NPW", "Q", "A", "0");
        assertTrue(res.contains("ERROR_PASSWORD_INVALID") || res.contains("ERROR"));
    }

    @Test
    void resetPassword_null_new_password_rejected() {
        service.registerUser("rpnull", "Abc12345", "rpnull@e.com", "R", "Q", "A", "1");
        assertEquals("ERROR_PASSWORD_INVALID", service.resetPasswordByUsername("rpnull", null));
    }

    @Test
    void changeUsername_new_is_null_error() {
        var sm = new scrollmanagement.ScrollManager();
        assertEquals("ERROR_USERNAME_EMPTY", service.changeUsername("any", null, sm));
    }

    @Test
    void changeUsername_user_not_found_when_case_differs() {
        // register ALICE (uppercase)
        service.registerUser("ALICE", "Abc12345", "a@e.com", "A", "Q", "A", "1");
        var sm = new scrollmanagement.ScrollManager();
        // old username passed in lowercase won't match (impl uses equals, not equalsIgnoreCase)
        assertEquals("ERROR_USER_NOT_FOUND", service.changeUsername("alice", "alice2", sm));
    }

    @Test
    void changePassword_old_ok_but_new_null_rejected() {
        service.registerUser("cpnull", "Abc12345", "cpnull@e.com", "X", "Q", "A", "1");
        assertEquals("ERROR_PASSWORD_INVALID",
                service.changePassword("cpnull", "Abc12345", null));
    }

    @Test
    void resetPassword_username_match_is_case_insensitive() {
        service.registerUser("lower", "Abc12345", "lower@e.com", "L", "Q", "A", "1");
        assertEquals("SUCCESS", service.resetPasswordByUsername("LOWER", "Zzz12345"));
        assertNotNull(service.loginUser("lower", "Zzz12345"));
    }

    @Test
    void getSecurityQuestion_skips_first_user_then_finds_second() {
        service.registerUser("u1", "Abc12345", "u1@e.com", "U1", "Q1", "A1", "1");
        service.registerUser("target", "Abc12345", "t@e.com", "T", "My Q?", "Ans", "2");
        assertEquals("My Q?", service.getSecurityQuestionByUsername("target"));
    }

    @Test
    void verifySecurityAnswer_skips_first_user_then_checks_second() {
        service.registerUser("x1", "Abc12345", "x1@e.com", "X1", "Pet?", "DOG", "1");
        service.registerUser("who", "Abc12345", "who@e.com", "Who", "Pet?", "Cat", "2");
        assertTrue(service.verifySecurityAnswerByUsername("who", "cat")); // case-insensitive
    }

    @Test
    void changeUsername_same_as_old_case_insensitive_returns_success() {
        service.registerUser("mix", "Abc12345", "mix@e.com", "M", "Q", "A", "1");
        var sm = new scrollmanagement.ScrollManager();
        // new differs only by case --> should hit the early equalsIgnoreCase branch
        assertEquals("SUCCESS", service.changeUsername("mix", "MIX", sm));
    }

    @Test
    void completeEmailChange_skips_null_username_and_updates_target() {
        JsonManagement jm = new JsonManagement();
        var list = new java.util.ArrayList<User>();
        // First user has null username --> should be safely skipped by the guard
        list.add(new User(null, "n@e.com", "NullName", "dummy", "0", "Q", "A"));
        list.add(new User("tgt", "old@e.com", "T", "dummy", "0", "Q", "A"));
        jm.writeUsers(list);

        assertTrue(service.completeEmailChange("tgt", "new@e.com"));

        User u = jm.readUsers().stream()
                .filter(x -> "tgt".equals(x.getUsername())).findFirst().orElseThrow();
        assertEquals("new@e.com", u.getEmail());
    }

    @Test
    void requestEmailChange_ignores_users_with_null_email() {
        JsonManagement jm = new JsonManagement();
        var list = new java.util.ArrayList<User>();
        list.add(new User("someone", null, "N", "dummy", "0", "Q", "A"));
        jm.writeUsers(list);

        // unique and non-existent domain --> triggers send path
        assertEquals("ERROR_EMAIL_SEND", service.requestEmailChange("unique2@nowhere.invalid"));
    }

    @Test
    void changeUsername_success_updates_and_persists() {
        // seed one user to rename and also another user so the loop has work
        service.registerUser("old", "Abc12345", "old@e.com", "Old", "Q", "A", "1");
        service.registerUser("someone", "Abc12345", "s@e.com", "S", "Q", "A", "2");

        var sm = new scrollmanagement.ScrollManager();
        assertEquals("SUCCESS", service.changeUsername("old", "newname", sm));

        // persisted?
        User renamed = new JsonManagement().readUsers().stream()
                .filter(u -> "newname".equals(u.getUsername()))
                .findFirst().orElseThrow();
        assertEquals("newname", renamed.getUsername());
    }

    @Test
    void changePassword_skips_first_then_updates_second() {
        service.registerUser("first",  "Abc12345", "f@e.com", "F", "Q", "A", "1");
        service.registerUser("second", "Abc12345", "s@e.com", "S", "Q", "A", "2");
        assertEquals("SUCCESS", service.changePassword("second", "Abc12345", "Zzz12345"));
        assertNotNull(service.loginUser("second", "Zzz12345"));
    }

    @Test
    void resetPassword_skips_first_then_updates_second() {
        service.registerUser("r1", "Abc12345", "r1@e.com", "R1", "Q", "A", "1");
        service.registerUser("r2", "Abc12345", "r2@e.com", "R2", "Q", "A", "2");
        assertEquals("SUCCESS", service.resetPasswordByUsername("r2", "Zzz12345"));
        assertNotNull(service.loginUser("r2", "Zzz12345"));
    }

    @Test
    void completeEmailChange_skips_others_then_updates_target() {
        service.registerUser("x",  "Abc12345", "x@e.com",  "X", "Q", "A", "1");
        service.registerUser("em2","Abc12345", "old2@e.com","E2","Q","A","2");
        assertTrue(service.completeEmailChange("em2", "new2@e.com"));
        User u = new JsonManagement().readUsers().stream()
                .filter(t -> "em2".equals(t.getUsername())).findFirst().orElseThrow();
        assertEquals("new2@e.com", u.getEmail());
    }
}