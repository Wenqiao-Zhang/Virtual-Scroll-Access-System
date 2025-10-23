package usermanagement;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import java.util.*;

public class AdminTest {

    @Test
    void constructor_setsRoleToADMIN() {
        Admin a = new Admin("root", "root@ex.com", "Root", "0400", "ID-10", "hash");

        // verify role was set to ADMIN by the constructor
        assertThat(a.getRole()).isEqualTo(User.Role.ADMIN);

        // display label should include (ADMIN) at the end
        assertThat(a.displayLabel()).contains(" (ADMIN)");
    }

    @Test
    void viewAllUsers_returnWhateverUserServiceProvides() {
        FakeJsonManagement store = new FakeJsonManagement();
        UserService svc = new UserService(store);

        // seed fake store with two users (writeUsers replaces in-memory list)
        List<User> seeded = new ArrayList<>();
        seeded.add(new User("a", "a@e.c", "Alice", "hash", "Q", "A"));
        seeded.add(new User("b", "b@e.c", "Bob", "hash", "Q", "B"));
        store.writeUsers(seeded);

        Admin admin = new Admin("root", "root@ex.com", "Root", "0400", "ID-10", "hash");

        List<User> seen = admin.viewAllUsers(svc);

        // check we got exactly what we seeded, size and some fields
        assertThat(seen).hasSize(2);
        assertThat(seen.get(0).getUsername()).isEqualTo("a");
        assertThat(seen.get(1).getUsername()).isEqualTo("b");
    }
}