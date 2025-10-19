package usermanagement;

import java.util.ArrayList;
import java.util.List;

public class FakeJsonManagement extends JsonManagement {

    private final List<User> users = new ArrayList<>();

    @Override
    public List<User> readUsers() {
        return new ArrayList<>(users);
    }

    @Override
    public void writeUsers(List<User> newUsers) {
        users.clear();
        users.addAll(newUsers);
    }

}
