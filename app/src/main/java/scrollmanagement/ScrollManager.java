package scrollmanagement;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

import loghistory.ActivityLogger;

/**
 * Manages all digital scrolls in the Virtual Scroll Access System (VSAS).
 * Handles adding, updating, deleting, viewing, searching, and downloading scrolls.
 */
public class ScrollManager {
    private static final String SCROLLS_FILE_PATH = "scrolls.json";
    private static final String DOWNLOADS_DIR =
        System.getProperty("user.home") + "/Desktop/downloads/";


    /**
     * Custom adapter to serialize and deserialize LocalDateTime as strings.
     */
    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        @Override
        public JsonElement serialize(LocalDateTime src, java.lang.reflect.Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, java.lang.reflect.Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDateTime.parse(json.getAsString());
        }
    }

    /**
     * Custom adapter for java.io.File (stores only absolute path as String)
     */
    private static class FileAdapter implements JsonSerializer<File>, JsonDeserializer<File> {
        @Override
        public JsonElement serialize(File src, java.lang.reflect.Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.getAbsolutePath());
        }

        @Override
        public File deserialize(JsonElement json, java.lang.reflect.Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return new File(json.getAsString());
        }
    }

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .registerTypeAdapter(File.class, new FileAdapter())
            .setPrettyPrinting()
            .create();

    private List<Scroll> scrolls;

    public ScrollManager() {
        this.scrolls = loadScrolls();
        ensureDownloadDir();
    }

    private void ensureDownloadDir() {
        File dir = new File(DOWNLOADS_DIR);
        if (!dir.exists()) dir.mkdir();
    }

    private List<Scroll> loadScrolls() {
        File file = new File(SCROLLS_FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Scroll>>(){}.getType();
            List<Scroll> result = gson.fromJson(reader, listType);
            return result != null ? result : new ArrayList<>();
        } catch (IOException | JsonSyntaxException e) {
            System.out.println("Error loading scrolls: " + e.getMessage());
            try {
                new FileWriter(file, false).close();
            } catch (IOException ignore) {}
            return new ArrayList<>();
        }
    }

    private void saveScrolls() {
        try (Writer writer = new FileWriter(SCROLLS_FILE_PATH)) {
            gson.toJson(scrolls, writer);
        } catch (IOException e) {
            System.out.println("Error saving scrolls: " + e.getMessage());
        }
    }

    public List<Scroll> getAllScrolls() {
        return new ArrayList<>(scrolls);
    }

    public void addScroll(String name, String uploaderId, File binaryFile) {
        Scroll scroll = new Scroll(name, uploaderId, binaryFile);
        scrolls.add(scroll);
        saveScrolls();
        ActivityLogger.task(uploaderId, "uploaded scroll", name);
    }

    public List<Scroll> getScrollsByUploader(String uploaderId) {
        List<Scroll> result = new ArrayList<>();
        for (Scroll s : scrolls) {
            if (s.getUploaderId().equals(uploaderId)) result.add(s);
        }
        return result;
    }

    public boolean updateScrollName(String scrollId, String newName, String uploaderId) {
        for (Scroll s : scrolls) {
            if (s.getScrollId().equals(scrollId) && s.getUploaderId().equals(uploaderId)) {
                String oldName = s.getScrollName(); 
                s.setScrollName(newName);
                saveScrolls();
                ActivityLogger.task(uploaderId, "renamed scroll", "'" + oldName + "' to '" + newName + "'");
                return true;
            }
        }
        System.out.println("Update failed: Scroll not found or no permission.");
        return false;
    }

    public boolean removeScroll(String scrollId, String uploaderId) {
        Iterator<Scroll> iterator = scrolls.iterator();
        while (iterator.hasNext()) {
            Scroll s = iterator.next();
            if (s.getScrollId().equals(scrollId) && s.getUploaderId().equals(uploaderId)) {
                String removedName = s.getScrollName(); 
                iterator.remove();
                saveScrolls();
                ActivityLogger.task(uploaderId, "removed scroll", removedName);
                return true;
            }
        }
        System.out.println("Delete failed: Scroll not found or no permission.");
        return false;
    }

    public List<Scroll> searchScrolls(
        String keyword, String uploaderId, String scrollId,
        String name, LocalDateTime fromDate, LocalDateTime toDate) {
            keyword = keyword != null ? keyword.toLowerCase() : "";
            List<Scroll> result = new ArrayList<>();

            for (Scroll s : scrolls) {
                boolean match = true;

                if (!keyword.isEmpty()) {
                    String combined = (s.getScrollName() + s.getScrollId() + s.getUploaderId()).toLowerCase();
                    if (!combined.contains(keyword)) match = false;
                }

                if (uploaderId != null && !uploaderId.isEmpty() &&
                        !s.getUploaderId().equalsIgnoreCase(uploaderId)) match = false;

                if (scrollId != null && !scrollId.isEmpty() &&
                        !s.getScrollId().equalsIgnoreCase(scrollId)) match = false;

                if (name != null && !name.isEmpty() &&
                        !s.getScrollName().toLowerCase().contains(name.toLowerCase())) match = false;

                if (fromDate != null && s.getUploadDate().isBefore(fromDate)) match = false;
                if (toDate != null && s.getUploadDate().isAfter(toDate)) match = false;

                if (match) result.add(s);
            }

            return result;
    }

    public boolean downloadScroll(String scrollId) {
        for (Scroll s : scrolls) {
            if (s.getScrollId().equals(scrollId)) {
                File source = s.getBinaryFile();
                if (!source.exists()) {
                    System.out.println("Original file missing. Cannot download.");
                    return false;
                }
                File dest = new File(DOWNLOADS_DIR + s.getScrollName() + ".bin");
                try {
                    Files.copy(source.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    s.incrementDownloadCount();
                    saveScrolls();
                    return true;
                } catch (IOException e) {
                    System.out.println("Download failed: " + e.getMessage());
                    return false;
                }
            }
        }
        return false;
    }

    public void updateUploaderId(String oldUploaderId, String newUploaderId) {
        boolean changed = false;
        for (Scroll s : this.scrolls) {
            if (s.getUploaderId().equals(oldUploaderId)) {
                s.setUploaderId(newUploaderId);
                changed = true;
            }
        }
        if (changed) {
            saveScrolls();
            ActivityLogger.task(newUploaderId, "transferred scroll ownership from", oldUploaderId + " -> " + newUploaderId);
        }
    }
}
