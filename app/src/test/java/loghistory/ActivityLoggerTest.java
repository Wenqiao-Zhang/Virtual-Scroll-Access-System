package loghistory;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;

class ActivityLoggerTest {
    Path logFile;
    @BeforeEach
    void cleanBefore() throws Exception {
        logFile = Paths.get("task_log.txt");  
        deleteIfExistsRecursively(logFile);   
    }

    @AfterEach
    void cleanAfter() throws Exception {
        deleteIfExistsRecursively(logFile);  
    }

    private static void deleteIfExistsRecursively(Path p) throws Exception {
        if (!Files.exists(p)) return;
        if (Files.isDirectory(p)) {
            try (var walk = Files.walk(p)) {
                walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (Exception ignored) {}
                });
            }
        } else {
            Files.deleteIfExists(p);
        }
    }

    @Test
    void writesSingleLine() throws Exception {
        ActivityLogger.task("hello");
        assertTrue(Files.exists(logFile));

        List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
        assertEquals(1, lines.size());
        assertTrue(
            lines.get(0).matches("^\\[\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\] hello$"),
            "should be like: [yyyy-MM-dd HH:mm:ss] hello"
        );
    }

    @Test
    void appendsOnSubsequentCalls() throws Exception {
        ActivityLogger.task("one");
        ActivityLogger.task("two");

        List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).endsWith("one"));
        assertTrue(lines.get(1).endsWith("two"));
    }

    @Test
    void userActionFormatsProperly() throws Exception {
        ActivityLogger.task("alice", "deleted", "file.txt");
        String line = Files.readAllLines(logFile, StandardCharsets.UTF_8).get(0);
        assertTrue(line.endsWith("alice deleted file.txt"));
    }

    @Test
    void userActionNullBlank() throws Exception {
        ActivityLogger.task("alice", "updated", (String) null);
        ActivityLogger.task("bob", "updated", "   ");

        List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).endsWith("alice updated"));
        assertTrue(lines.get(1).endsWith("bob updated"));
    }

    @Test
    void userAction_login() throws Exception {
        ActivityLogger.task("alice", "logged-in");
        String line = Files.readAllLines(logFile, StandardCharsets.UTF_8).get(0);
        assertTrue(line.endsWith("alice logged-in"));
    }

    @Test
    void printsErrorWhenIoException() throws Exception {
        Files.createDirectory(logFile);

        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        PrintStream oldErr = System.err;
        System.setErr(new PrintStream(errBuf, true, StandardCharsets.UTF_8));
        try {
            ActivityLogger.task("boom");
        } finally {
            System.setErr(oldErr);
        }

        String stderr = errBuf.toString(StandardCharsets.UTF_8);
        assertTrue(stderr.contains("[ActivityLogger]"), "should print error prefix to System.err");
        assertTrue(Files.isDirectory(logFile)); 
    }
}
