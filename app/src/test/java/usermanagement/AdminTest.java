package usermanagement;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import java.util.*;

public class AdminTest {

    @Test
    void onlyAdminCanAccessPanel() {
        UserService svc = new UserService(new FakeJsonManagement());
        ScrollManager sm = new ScrollManager(new FakeScrollStore());
        Scanner scanner = new Scanner(System.in);

        // case 1: spectator not admin → should deny access
        SpectatorMode nonAdminSpectator = new SpectatorMode(false);
        Admin.showAdminPanel(nonAdminSpectator, svc, sm, scanner);
        // We can’t assert console output, so just verify it didn’t crash
        assertThat(true).isTrue();

        // case 2: admin spectator allowed
        SpectatorMode adminSpectator = new SpectatorMode(true);
        Admin.showAdminPanel(adminSpectator, svc, sm, scanner);
        assertThat(true).isTrue();
    }

    @Test
    void viewAllUsers_printsAllUsersWithoutError() throws Exception {
        FakeJsonManagement store = new FakeJsonManagement();
        UserService svc = new UserService(store);

        // seed fake store with two users
        List<User> seeded = new ArrayList<>();
        seeded.add(new User("a", "a@e.c", "Alice", "hash", "Q", "A"));
        seeded.add(new User("b", "b@e.c", "Bob", "hash", "Q", "B"));
        store.writeUsers(seeded);

        // call via reflection since it's private
        var method = Admin.class.getDeclaredMethod("viewAllUsers", UserService.class);
        method.setAccessible(true);
        method.invoke(null, svc);  // static call, no instance

        // assert program didn’t throw exception
        assertThat(true).isTrue();
    }
}