package loghistory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public final class ActivityLogger {
    private static final Path FILE = Paths.get("task_log.txt");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ActivityLogger() {} 

    public static void task(String line) {
        String msg = "[" + LocalDateTime.now().format(FMT) + "] " + line;
        try {
            Files.writeString(
                FILE,
                msg + System.lineSeparator(),         
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,            
                StandardOpenOption.APPEND             
            );
        } catch (IOException e) {
            System.err.println("[ActivityLogger] " + e.getMessage());
        }
    }

    public static void task(String userName, String action, String what) {
        String tail = (what == null || what.isBlank()) ? "" : " " + what;
        task(userName + " " + action + tail);
    }

    public static void task(String userName, String action) {
        task(userName + " " + action);
    }
}
