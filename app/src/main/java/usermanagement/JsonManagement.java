package usermanagement;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonManagement {
    private static final String OUTPUT_FILE_PATH = "user.json";
    private final Gson gson = new Gson();

    public List<User> readUsers() {
        File outputFile = new File(OUTPUT_FILE_PATH);

        if (!outputFile.exists()) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(outputFile)) {
            Type userListType = new TypeToken<ArrayList<User>>(){}.getType();
            List<User> users = gson.fromJson(reader, userListType);
            return users == null ? new ArrayList<>() : users;
        } catch (IOException e) {
            System.out.println("Error reading users file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void writeUsers(List<User> users) {
        try (FileWriter writer = new FileWriter(OUTPUT_FILE_PATH)) {
            gson.toJson(users, writer);
        } catch (IOException e) {
            System.out.println("Error writing to users file: " + e.getMessage());
        }
    }
}