package scrollmanagement;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScrollManagerTest {

    private File tempHome;
    private File desktopDir;
    private File downloadsDir;
    private File tempScrollFile;   // 
    private ScrollManager manager;

    @BeforeEach
    void setUp() throws Exception {
        // Fake HOME so downloads go into a safe temporary area
        tempHome = Files.createTempDirectory("fake_home").toFile();
        System.setProperty("user.home", tempHome.getAbsolutePath());

        // Create Desktop
        desktopDir = new File(tempHome, "Desktop");
        desktopDir.mkdirs();

        // Ensure scrolls.json always starts EMPTY to avoid leftover
        File existing = new File("scrolls.json");
        if (existing.exists()) existing.delete();

        // Create a dummy scroll file for upload
        tempScrollFile = new File(tempHome, "scroll.bin");
        try (FileWriter writer = new FileWriter(tempScrollFile)) {
            writer.write("dummy");
        }

        // New manager instance (now loads empty scroll list)
        manager = new ScrollManager();

        // Downloads should appear here s
        downloadsDir = new File(tempHome, "Desktop/downloads");
    }

    @AfterEach
    void tearDown() {
        deleteRecursively(tempHome);
    }

    @Test
    void testAddScrollStoresScroll() {
        manager.addScroll("Test Scroll", "user123", tempScrollFile);
        List<Scroll> result = manager.getAllScrolls();
        assertEquals(1, result.size());
        assertEquals("Test Scroll", result.get(0).getScrollName());
        assertEquals("user123", result.get(0).getUploaderId());
    }

    @Test
    void testGetScrollsByUploader() {
        manager.addScroll("A", "user1", tempScrollFile);
        manager.addScroll("B", "user2", tempScrollFile);
        List<Scroll> result = manager.getScrollsByUploader("user1");
        assertEquals(1, result.size());
        assertEquals("A", result.get(0).getScrollName());
    }

    @Test
    void testUpdateScrollNameSuccess() {
        manager.addScroll("OldName", "user123", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);
        boolean ok = manager.updateScrollName(s.getScrollId(), "NewName", "user123");
        assertTrue(ok);
        assertEquals("NewName", manager.getAllScrolls().get(0).getScrollName());
    }

    @Test
    void testUpdateScrollNameFailsWhenWrongUser() {
        manager.addScroll("OldName", "user123", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);
        boolean ok = manager.updateScrollName(s.getScrollId(), "NewName", "wrongUser");
        assertFalse(ok);
        assertEquals("OldName", manager.getAllScrolls().get(0).getScrollName());
    }

    @Test
    void testRemoveScrollSuccess() {
        manager.addScroll("DeleteMe", "user123", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);
        assertTrue(manager.removeScroll(s.getScrollId(), "user123"));
        assertTrue(manager.getAllScrolls().isEmpty());
    }

    @Test
    void testRemoveScrollFailsWrongUser() {
        manager.addScroll("DeleteMe", "user123", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);
        assertFalse(manager.removeScroll(s.getScrollId(), "wrongUser"));
        assertEquals(1, manager.getAllScrolls().size());
    }

    @Test
    void testSearchScrollByName() {
        manager.addScroll("LegendScroll", "user123", tempScrollFile);
        List<Scroll> result = manager.searchScrolls("", null, null, "Legend", null, null);
        assertEquals(1, result.size());
        assertEquals("LegendScroll", result.get(0).getScrollName());
    }

    // helper function
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) deleteRecursively(k);
        }
        f.delete();
    }
}
