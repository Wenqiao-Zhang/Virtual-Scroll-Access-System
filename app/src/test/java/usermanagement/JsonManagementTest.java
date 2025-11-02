package usermanagement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JsonManagementTest {

    private String originalUserDir;

    private void setUserDir(Path dir) {
        originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", dir.toAbsolutePath().toString());
    }

    @AfterEach
    void restoreUserDir() {
        if (originalUserDir != null) {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    // helpers

    private Path dataDir() {
        return Paths.get("data");
    }

    private Path usersFile() {
        return dataDir().resolve("user.json");
    }

    // tests

    @Test
    void readUsers_returnsEmpty_whenJsonNull(@TempDir Path tmp) throws IOException {
        setUserDir(tmp);

        Files.createDirectories(dataDir());
        Files.writeString(usersFile(), "null"); // gson.fromJson -> null

        JsonManagement jm = new JsonManagement(); // should not overwrite our existing file
        List<User> users = jm.readUsers();

        assertNotNull(users);
        assertTrue(users.isEmpty(), "null in file should map to empty list");
    }

    @Test
    void readUsers_returnsEmpty_whenFileMissing(@TempDir Path tmp) throws IOException {
        setUserDir(tmp);

        // set up folder then delete the file to trigger IOException path
        JsonManagement jm = new JsonManagement();
        Files.deleteIfExists(usersFile());

        List<User> users = jm.readUsers();
        assertNotNull(users);
        assertEquals(0, users.size());
    }

    @Test
    void writeUsers_writesEmptyArray_ok(@TempDir Path tmp) throws IOException {
        setUserDir(tmp);

        JsonManagement jm = new JsonManagement();

        jm.writeUsers(Collections.emptyList());

        String content = Files.readString(usersFile(), StandardCharsets.UTF_8).trim();
        assertEquals("[]", content);
    }

    @Test
    void writeUsers_handlesIOException_gracefully(@TempDir Path tmp) throws IOException {
        setUserDir(tmp);

        JsonManagement jm = new JsonManagement();

        Files.deleteIfExists(usersFile());
        Files.createDirectory(usersFile());

        assertDoesNotThrow(() -> jm.writeUsers(new ArrayList<>()));

        assertTrue(Files.isDirectory(usersFile()));
    }

    @Test
    void readThenWrite_roundTrip_withEmptyList(@TempDir Path tmp) {
        setUserDir(tmp);
        JsonManagement jm = new JsonManagement();

        // read default empty file
        List<User> users = jm.readUsers();
        assertTrue(users.isEmpty());

        // write back and re-read
        jm.writeUsers(users);
        List<User> again = jm.readUsers();
        assertTrue(again.isEmpty());
    }
}