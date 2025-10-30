package usermanagement;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class JsonManagement {
    private static final Path DATA_DIR = Paths.get("data");                 // ./data
    private static final Path USERS_PATH = DATA_DIR.resolve("user.json");   // ./data/user.json

    private final Gson gson = new Gson();

    public JsonManagement() {
        try {
            Files.createDirectories(DATA_DIR);
            if (!Files.exists(USERS_PATH)) {
                Files.writeString(USERS_PATH, "[]"); // init empty array
            }
            // Helpful one-time log to confirm the real file being used:
            // System.out.println("[VSAS] Users JSON at: " + USERS_PATH.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Failed to init data dir/files", e);
        }
    }

    public List<User> readUsers() {
        try (Reader reader = Files.newBufferedReader(USERS_PATH)) {
            Type userListType = new TypeToken<ArrayList<User>>(){}.getType();
            List<User> users = gson.fromJson(reader, userListType);
            return users == null ? new ArrayList<>() : users;
        } catch (IOException e) {
            System.out.println("Error reading users file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void writeUsers(List<User> users) {
        try (Writer writer = Files.newBufferedWriter(USERS_PATH,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            gson.toJson(users, writer);
        } catch (IOException e) {
            System.out.println("Error writing to users file: " + e.getMessage());
        }
    }
}
