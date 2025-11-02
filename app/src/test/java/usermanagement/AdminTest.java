package usermanagement;

import scrollmanagement.ScrollManager;
import scrollmanagement.Scroll;
import org.junit.jupiter.api.*;

import java.io.*;
import java.nio.file.*;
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

    // Helper that build real SpectatorMode that is allowed to see admin panel
    private SpectatorMode adminSpectatorMode() {
        User admin = new User(
                "admin",
                "admin@e.com",
                "Admin",
                "pass1234",
                "0400",
                "Q1",
                "A1"
        );
        admin.setRole(User.Role.ADMIN);
        return new SpectatorMode(admin);
    }

    // in memory UserService, only override what's needed
    static class StubUserService extends UserService {
        private final List<User> store = new ArrayList<>();

        void seed(User u) {
            store.add(u);
        }

        @Override
        public List<User> getAllUsers() {
            return new ArrayList<>(store);
        }

        @Override public boolean deleteUser(String username) {  // make delete succeed
            return true;
        }

        @Override public boolean setUserRole(String username, User.Role role) { // make promote succeed
            return true;
        }
    }

    static class StubScrollManager extends scrollmanagement.ScrollManager {        // subclass manager
        @Override public java.util.List<scrollmanagement.Scroll> getAllScrolls() { // override fetch
            return java.util.Collections.emptyList();                              // no scrolls --> still runs path
        }
    }

    static class AddUserStubService extends UserService {
        private final List<User> store = new ArrayList<>();
        boolean promotedToAdmin = false;

        void seed(User u) {
            store.add(u);
        }

        @Override
        public List<User> getAllUsers() {
            return new ArrayList<>(store);
        }

        @Override
        public String sendEmailVerificationCode(String email) {
            return "123456";
        }

        @Override
        public boolean verifyEmailCode(String email, String entered) {
            return "123456".equals(entered);
        }

        @Override public String registerUser(String u, String p, String e, String n, String q, String a, String ph) {
            store.add(new User(u, e, n, "Hash1234", ph, q, a));
            return "SUCCESS";
        }
        @Override public boolean setUserRole(String username, User.Role role) {
            promotedToAdmin = (role == User.Role.ADMIN);
            return true;
        }
    }

    private PrintStream oldOut;
    private ByteArrayOutputStream buf;

    @BeforeEach
    void captureConsole() {
        oldOut = System.out;
        buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
    }

    @AfterEach
    void restoreConsole() {
        System.setOut(oldOut);
    }

    @Test
    void deny_when_spectator_is_null() {
        Admin.showAdminPanel(
                null,
                new StubUserService(),
                new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(new byte[0]))
        );
        assertTrue(buf.toString().contains("[Denied]"));
    }

    @Test
    void invalid_option_then_exit() {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        Scanner in = new Scanner(new ByteArrayInputStream("x\n0\n".getBytes()));
        Admin.showAdminPanel(
                spec,
                us,
                new scrollmanagement.ScrollManager(),
                in
        );
        String out = buf.toString();
        assertTrue(out.contains("Invalid option."));
    }

    @Test
    void view_all_users_then_exit() {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        us.seed(new User("jerry", "j@e.com", "Jerry", "Abcd1234", "111", "Q?", "A"));
        us.seed(new User("tom", "t@e.com", "Tom", "Efgh5678", "222", "Q?", "A"));

        Scanner in = new Scanner(new ByteArrayInputStream("1\n0\n".getBytes()));
        Admin.showAdminPanel(
                spec,
                us,
                new scrollmanagement.ScrollManager(),
                in
        );
        String out = buf.toString();
        assertTrue(out.contains("--- All Registered Users ---"));
        assertTrue(out.contains("jerry"));
        assertTrue(out.contains("tom"));
    }

    @Test
    void view_stats_then_exit_with_empty_data() {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        Scanner in = new Scanner(new ByteArrayInputStream("5\n0\n".getBytes()));
        Admin.showAdminPanel(spec, us, new StubScrollManager(), in);
        String out = buf.toString();
        assertTrue(out.contains("VSAS Statistics"));
        assertTrue(out.contains("Total Scrolls Registered: 0"));
    }

    @Test
    void delete_user_success_then_exit() {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        Scanner in = new Scanner(new ByteArrayInputStream("3\nsomeone\n0\n".getBytes()));
        Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(), in);
        assertTrue(buf.toString().contains("[SUCCESS] User deleted."));
    }

    @Test
    void promote_user_success_then_exit() {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        Scanner in = new Scanner(new ByteArrayInputStream("4\nsomeone\n0\n".getBytes()));
        Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(), in);
        assertTrue(buf.toString().contains("[SUCCESS] Promoted to ADMIN."));
    }

    @Test
    void download_task_log_copies_to_desktop_log_then_exit() throws Exception {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        // create the source file Admin expects
        Path src = Paths.get("task_log.txt");
        Files.writeString(src, "hello log", StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);

        String oldHome = System.getProperty("user.home");
        Path fakeHome = Files.createTempDirectory("home");
        Files.createDirectories(fakeHome.resolve("Desktop"));
        System.setProperty("user.home", fakeHome.toString());
        try {
            Scanner in = new Scanner(new ByteArrayInputStream("6\n0\n".getBytes()));
            Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(), in);
            Path expected = fakeHome.resolve("Desktop").resolve("log")
                    .resolve("task_log_downloaded.txt");
            assertTrue(Files.exists(expected), "downloaded file should exist");
            assertTrue(buf.toString().contains("[SUCCESS] Log file successfully copied"));
        } finally {
            System.setProperty("user.home", oldHome);
            Files.deleteIfExists(src);
        }
    }

    @Test
    void add_user_success_as_ADMIN_then_exit() {
        SpectatorMode spec = adminSpectatorMode();
        AddUserStubService us = new AddUserStubService();

        String input = String.join("\n",
                "2",
                "bad",
                "new@ex.com",
                "123456",
                "newuser",
                "Abc12345",
                "New Name",
                "012345678",
                "Q?",
                "A",
                "ADMIN",
                "0"
        ) + "\n";

        Admin.showAdminPanel(
                spec,
                us,
                new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes()))
        );
        String out = buf.toString();
        assertTrue(out.contains("[SUCCESS] User created with role: ADMIN"));
        assertTrue(us.promotedToAdmin, "setUserRole should be called for ADMIN role");
    }

    @Test
    void add_user_invalid_email_then_wrong_code_returns() {
        SpectatorMode spec = adminSpectatorMode();
        AddUserStubService us = new AddUserStubService();

        String input = String.join("\n",
                "2",
                "bad",
                "ok@ex.com",
                "000000",
                "0"
        ) + "\n";

        Admin.showAdminPanel(
                spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes()))
        );

        String out = buf.toString();
        assertTrue(out.contains("Invalid email format."));
        assertTrue(out.contains("[Fail] Wrong verification code."));
    }

    @Test
    void add_user_email_already_exists_then_retry_with_new_email() {
        SpectatorMode spec = adminSpectatorMode();
        AddUserStubService us = new AddUserStubService();
        us.seed(new User("someone", "dup@ex.com", "X", "Abc12345", "000", "Q", "A"));

        String input = String.join("\n",
                "2",
                "dup@ex.com",   // triggers "This email already exists."
                "ok2@ex.com",   // second attempt (valid & unique)
                "000000",       // wrong code -> return from addUser
                "0"
        ) + "\n";

        Admin.showAdminPanel(
                spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes()))
        );

        String out = buf.toString();
        assertTrue(out.contains("This email already exists."));
        assertTrue(out.contains("[Fail] Wrong verification code."));
    }


    static class DeletionsFailService extends UserService {
        @Override public List<User> getAllUsers() { return java.util.Collections.emptyList(); }
        @Override public boolean deleteUser(String username) { return false; }
    }

    @Test
    void delete_user_fail_prints_not_found() {
        SpectatorMode spec = adminSpectatorMode();
        DeletionsFailService us = new DeletionsFailService();

        String input = String.join("\n", "3", "who", "0") + "\n";
        Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes())));

        assertTrue(buf.toString().contains("[Fail] User not found."));
    }

    static class PromotionsFailService extends UserService {
        @Override
        public List<User> getAllUsers() {
            return java.util.Collections.emptyList();
        }

        @Override
        public boolean setUserRole(String username, User.Role role) {
            return false;
        }
    }

    @Test
    void promote_user_fail_prints_not_found() {
        SpectatorMode spec = adminSpectatorMode();
        PromotionsFailService us = new PromotionsFailService();

        String input = String.join("\n", "4", "who", "0") + "\n";
        Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes())));

        assertTrue(buf.toString().contains("[Fail] User not found."));
    }

    static class RegisterFailsService extends UserService {
        @Override
        public List<User> getAllUsers() {
            return java.util.Collections.emptyList();
        }

        @Override
        public String sendEmailVerificationCode(String email) {
            return "123456";
        }

        @Override
        public boolean verifyEmailCode(String email, String code) {
            return "123456".equals(code);
        }

        @Override
        public String registerUser(String u, String p, String e, String n, String q, String a, String ph) {
            return "ERROR_USERNAME_EXISTS";
        }
    }

    @Test
    void add_user_register_fails_prints_fail_message() {
        SpectatorMode spec = adminSpectatorMode();
        RegisterFailsService us = new RegisterFailsService();

        String input = String.join("\n",
                "2",
                "ok@ex.com",   // email
                "123456",      // correct code
                "newuser",     // username
                "Abc12345",    // password
                "New Name",    // full name
                "012345678",   // phone
                "Q?",          // secQ
                "A",           // secA
                "GENERAL",     // role
                "0"
        ) + "\n";

        Admin.showAdminPanel(
                spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes()))
        );
        assertTrue(buf.toString().contains("[Fail] ERROR_USERNAME_EXISTS"));
    }

    static class ThrowingEmailService extends UserService {
        @Override
        public List<User> getAllUsers() {
            return java.util.Collections.emptyList();
        }

        @Override
        public String sendEmailVerificationCode(String email) {
            throw new RuntimeException("boom");
        }
    }

    @Test
    void add_user_email_send_fails_shows_message_and_returns() {
        SpectatorMode spec = adminSpectatorMode();
        ThrowingEmailService us = new ThrowingEmailService();

        String input = String.join("\n",
                "2",
                "ok@ex.com", // valid email
                "0"
        ) + "\n";

        Admin.showAdminPanel(
                spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes()))
        );
        assertTrue(buf.toString().contains("[Fail] Could not send verification email."));
    }

    @Test
    void add_user_validations_then_default_GENERAL_role_no_promotion() {
        SpectatorMode spec = adminSpectatorMode();
        AddUserStubService us = new AddUserStubService();
        // seed one existing username to trigger "Username already exists."
        us.seed(new User("taken", "t@ex.com", "Taker", "Abc12345", "0123", "Q", "A"));

        String input = String.join("\n",
                "2",  // menu: Add user
                "ok@ex.com",    // email (valid, unique)
                "123456",       // email code (correct for AddUserStubService)
                "",             // username empty -> "Username cannot be empty."
                "taken",        // username already taken -> "Username already exists."
                "newbie",       // username ok
                "short",        // password bad -> regex fail
                "Abc12345",     // password ok
                "",             // full name blank
                "New Person",   // full name ok
                "bad phone",    // phone invalid
                "012345678",    // phone ok
                "",             // security Q blank
                "Q?",           // security Q ok
                "",             // security A blank
                "A",            // security A ok
                "",             // role left blank -> default GENERAL
                "0"             // exit
        ) + "\n";

        Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes())));

        String out = buf.toString();
        assertTrue(out.contains("Username cannot be empty."));
        assertTrue(out.contains("Username already exists."));
        assertTrue(out.contains("Password must be EXACTLY 8 letters/numbers, no symbols."));
        assertTrue(out.contains("Full name cannot be blank."));
        assertTrue(out.contains("Phone must be digits only (8–15 digits)."));
        assertTrue(out.contains("Security question cannot be blank."));
        assertTrue(out.contains("Security answer cannot be blank."));
        assertTrue(out.contains("[SUCCESS] User created with role: GENERAL"));
        assertFalse(us.promotedToAdmin, "No promotion should happen for GENERAL role.");
    }

    @Test
    void download_task_log_no_desktop_uses_home_base() throws Exception {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();

        // Ensure source file exists
        Path src = Paths.get("task_log.txt");
        Files.writeString(src, "content", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        String oldHome = System.getProperty("user.home");
        Path fakeHome = Files.createTempDirectory("h");
        // IMPORTANT: do NOT create a "Desktop" dir here — that hits the fallback branch
        System.setProperty("user.home", fakeHome.toString());
        try {
            String input = String.join("\n", "6", "0") + "\n";
            Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(),
                    new Scanner(new ByteArrayInputStream(input.getBytes())));

            String out = buf.toString();
            assertTrue(out.contains("'Desktop' directory not found. Using user's home directory as base."));
            // file should land under <home>/log/task_log_downloaded.txt
            Path expected = fakeHome.resolve("log").resolve("task_log_downloaded.txt");
            assertTrue(Files.exists(expected));
        } finally {
            System.setProperty("user.home", oldHome);
            Files.deleteIfExists(src);
        }
    }

    @Test
    void add_user_wrong_code_immediately_returns() {
        SpectatorMode spec = adminSpectatorMode();
        AddUserStubService us = new AddUserStubService();
        String input = String.join("\n",
                "2",
                "ok2@ex.com",  // valid email
                "000000",      // wrong code -> early return
                "0"
        ) + "\n";
        Admin.showAdminPanel(spec, us, new scrollmanagement.ScrollManager(),
                new Scanner(new ByteArrayInputStream(input.getBytes())));
        assertTrue(buf.toString().contains("[Fail] Wrong verification code."));
    }

    @Test
    void download_task_log_cannot_create_target_dir_shows_fail() throws Exception {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();

        // Ensure the source file exists so can get past the first guard
        Path src = Paths.get("task_log.txt");
        Files.writeString(src, "content", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        String oldHome = System.getProperty("user.home");
        Path fakeHome = Files.createTempDirectory("home_credir_fail");
        Path desktop = fakeHome.resolve("Desktop");
        Files.createDirectories(desktop);

        // create a FILE named "log" so createDirectories(...) throws
        Files.writeString(desktop.resolve("log"), "I block directory creation");

        System.setProperty("user.home", fakeHome.toString());
        try {
            String input = String.join("\n", "6", "0") + "\n";
            Admin.showAdminPanel(
                    spec, us, new scrollmanagement.ScrollManager(),
                    new Scanner(new ByteArrayInputStream(input.getBytes()))
            );
            String out = buf.toString();
            assertTrue(out.contains("[Fail] Could not create target directory at:"), out);
            assertTrue(out.contains("Error:"), out);
        } finally {
            System.setProperty("user.home", oldHome);
            Files.deleteIfExists(src);
        }
    }

    static class NonEmptyScrolls extends scrollmanagement.ScrollManager {
        @Override
        public java.util.List<scrollmanagement.Scroll> getAllScrolls() {
            java.util.List<scrollmanagement.Scroll> list = new java.util.ArrayList<>();

            // create real Scroll objects
            Scroll s1 = new Scroll("S1", "alice", new java.io.File("dummy1.bin"));
            for (int i = 0; i < 3; i++) s1.incrementDownloadCount();

            Scroll s2 = new Scroll("S2", "bob", new java.io.File("dummy2.bin"));
            for (int i = 0; i < 5; i++) s2.incrementDownloadCount();

            Scroll s3 = new Scroll("S3", "alice", new java.io.File("dummy3.bin"));
            for (int i = 0; i < 2; i++) s3.incrementDownloadCount();

            list.add(s1);
            list.add(s2);
            list.add(s3);
            return list;
        }
    }

    @Test
    void view_stats_with_data_prints_uploads_and_downloads_lists() {
        SpectatorMode spec = adminSpectatorMode();
        StubUserService us = new StubUserService();
        Scanner in = new Scanner(new ByteArrayInputStream("5\n0\n".getBytes()));

        Admin.showAdminPanel(spec, us, new NonEmptyScrolls(), in);
        String out = buf.toString();

        assertTrue(out.contains("VSAS Statistics"));
        assertTrue(out.contains("Total Scrolls Registered: 3"));
        assertTrue(out.contains("Total Downloads (All Time): 10"));
        assertTrue(out.contains("Uploads by User"));
        assertTrue(out.contains("Downloads by Uploader"));
        assertTrue(out.contains("alice"));
        assertTrue(out.contains("bob"));
    }
}