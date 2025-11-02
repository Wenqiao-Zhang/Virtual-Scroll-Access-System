package scrollmanagement;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.Files;
import java.util.List;
import java.time.LocalDateTime;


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

    // More tests
     
    @Test
    void testDownloadScrollFailsWhenSourceMissing() { 
        // verifies failure when source file is missing
        manager.addScroll("Broken", "user123", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);

        assertTrue(s.getBinaryFile().delete());
        assertFalse(manager.downloadScroll(s.getScrollId()));
    }

    @Test
    void testSearchByVariousCriteria() { 
        // verifies keyword, uploader, id, name, and date filters
        manager.addScroll("LegendScroll", "alice", tempScrollFile);
        manager.addScroll("Notes", "bob", tempScrollFile);
        Scroll target = manager.getAllScrolls().get(0);

        String idFrag = target.getScrollId().substring(0, 6).toLowerCase();
        assertEquals(1, manager.searchScrolls(idFrag, "", "", "", null, null).size());
        assertEquals(1, manager.searchScrolls("", "alice", "", "", null, null).size());
        assertEquals(1, manager.searchScrolls("", "", target.getScrollId(), "", null, null).size());
        assertEquals(1, manager.searchScrolls("", "", "", "legend", null, null).size());

        LocalDateTime now = LocalDateTime.now();
        assertEquals(2, manager.searchScrolls("", "", "", "", now.minusDays(1), now.plusDays(1)).size());
        assertEquals(0, manager.searchScrolls("", "", "", "", now.minusDays(10), now.minusDays(5)).size());
    }

    @Test
    void testPersistenceReload() { 
     // verifies scrolls.json save/load behavior
        manager.addScroll("Persist", "u1", tempScrollFile);
        String pathBefore = manager.getAllScrolls().get(0).getBinaryFile().getAbsolutePath();

        ScrollManager manager2 = new ScrollManager();
        Scroll s = manager2.getAllScrolls().get(0);

        assertEquals("Persist", s.getScrollName());
        assertEquals("u1", s.getUploaderId());
        assertEquals(pathBefore, s.getBinaryFile().getAbsolutePath());
        assertNotNull(s.getUploadDate());
        assertNotNull(s.getLastModified());
    }

    @Test
    void testMalformedJsonLoadsEmpty() throws Exception { 
        // verifies graceful recovery from invalid JSON
        try (FileWriter fw = new FileWriter("scrolls.json")) { fw.write("{ bad json"); }
        ScrollManager bad = new ScrollManager();
        assertTrue(bad.getAllScrolls().isEmpty());
    }

    @Test
    void testUpdateScrollNameNotFound() { 
        // verifies update fails when ID does not match
        manager.addScroll("X", "u", tempScrollFile);
        assertFalse(manager.updateScrollName("no-id", "Y", "u"));
        assertEquals("X", manager.getAllScrolls().get(0).getScrollName());
    }

    @Test
    void testRemoveScrollNotFound() { 
        // verifies remove fails when ID does not match
        manager.addScroll("X", "u", tempScrollFile);
        assertFalse(manager.removeScroll("no-id", "u"));
        assertEquals(1, manager.getAllScrolls().size());
    }

    @Test
    void testGetScrollsByUploaderNoResults() { 
        // verifies empty list returned when none match
        manager.addScroll("A", "u1", tempScrollFile);
        assertTrue(manager.getScrollsByUploader("u2").isEmpty());
    }

    @Test
    void testGetAllScrollsDefensiveCopy() { 
     // verifies returned list does not allow external modification
        manager.addScroll("A", "u", tempScrollFile);
        List<Scroll> copy = manager.getAllScrolls();
        copy.clear();
        assertEquals(1, manager.getAllScrolls().size());
    }

    @Test
    void testLoadScrollsWhenFileExistsButEmpty() throws Exception { 
        // loadScrolls: empty file case
        try (FileWriter fw = new FileWriter("scrolls.json")) { fw.write(""); }
        ScrollManager m = new ScrollManager();
        assertTrue(m.getAllScrolls().isEmpty());
    }

    @Test
    void testDownloadScrollFailsWhenIdNotFound() { 
        // downloadScroll: id not found
        manager.addScroll("X", "u", tempScrollFile);
        assertFalse(manager.downloadScroll("no-such-id"));
    }

    @Test
    void testSearchReturnsAllWhenNoFilters() { 
        // searchScrolls: no filters → return all
        manager.addScroll("A", "u1", tempScrollFile);
        manager.addScroll("B", "u2", tempScrollFile);
        List<Scroll> result = manager.searchScrolls("", "", "", "", null, null);
        assertEquals(2, result.size());
    }

    @Test
    void testSearchKeywordNoMatches() { 
        // searchScrolls: keyword mismatch
        manager.addScroll("ScrollOne", "u1", tempScrollFile);
        List<Scroll> result = manager.searchScrolls("nomatch", "", "", "", null, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testEnsureDownloadDirWhenAlreadyExists() { 
        // verifies no error if already exists
        downloadsDir.mkdirs();
        ScrollManager m2 = new ScrollManager();
        assertTrue(downloadsDir.exists());
    }

    @Test
    void testSearchKeywordMatchesCombinedFields() {
        // Search: keyword must match across name + uploader + id
        manager.addScroll("Alpha", "userXYZ", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);

        String keyword = s.getUploaderId().substring(2, 5).toLowerCase();
        List<Scroll> result = manager.searchScrolls(keyword, "", "", "", null, null);

        assertEquals(1, result.size());
        assertEquals("Alpha", result.get(0).getScrollName());
    }

    @Test
    void testSearchNameCaseInsensitive() {
        // Search: name filter should not match when casing differs incorrectly
        manager.addScroll("CaseTestScroll", "u", tempScrollFile);
        assertEquals(1, manager.searchScrolls("", "", "", "casetest", null, null).size());
    }

    @Test
    void testSearchUploaderNameMismatchReturnsEmpty() {
        // Search: verify uploader + name mismatch produces zero results
        manager.addScroll("DocA", "bob", tempScrollFile);
        List<Scroll> result = manager.searchScrolls("", "alice", "", "DocA", null, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testDownloadScrollFailsWhenCopyThrowsIOException() throws Exception {
        manager.addScroll("FailCopy", "user123", tempScrollFile);
        Scroll s = manager.getAllScrolls().get(0);

        File downloads = new File(System.getProperty("user.home") + "/Desktop/downloads");
        downloads.mkdirs();
        downloads.setWritable(false); 

        assertFalse(manager.downloadScroll(s.getScrollId()));

        downloads.setWritable(true); 
    }

    @Test
    void testEnsureDownloadDirWhenDirectoryExistsBeforeConstructor() {
        File downloads = new File(System.getProperty("user.home") + "/Desktop/downloads");
        downloads.mkdirs();

        ScrollManager m2 = new ScrollManager();
        assertTrue(downloads.exists());
    }

    @Test
    void testUpdateUploaderIdChangesMatchingScrolls() { 
        // verifies uploader ID updated and persisted
        manager.addScroll("Scroll1", "oldUser", tempScrollFile);
        manager.addScroll("Scroll2", "oldUser", tempScrollFile);
        manager.addScroll("Scroll3", "anotherUser", tempScrollFile);

        manager.updateUploaderId("oldUser", "newUser");

        ScrollManager reloaded = new ScrollManager();
        long count = reloaded.getAllScrolls().stream()
            .filter(s -> s.getUploaderId().equals("newUser"))
            .count();

        assertEquals(2, count);
    }

    @Test
    void testUpdateUploaderIdNoMatchDoesNothing() { 
        // verifies no change if no uploader matches
        manager.addScroll("A", "someone", tempScrollFile);

        manager.updateUploaderId("notMatch", "newUser");

        ScrollManager reloaded = new ScrollManager();
        assertEquals("someone", reloaded.getAllScrolls().get(0).getUploaderId());
    }

    @Test
    void testUpdateUploaderIdDoesNotChangeOtherFields() { 
        // verifies name + file + dates unchanged
        manager.addScroll("KeepName", "oldUser", tempScrollFile);
        Scroll before = manager.getAllScrolls().get(0);

        manager.updateUploaderId("oldUser", "newUser");

        Scroll after = new ScrollManager().getAllScrolls().get(0);

        assertEquals("KeepName", after.getScrollName());
        assertEquals(before.getBinaryFile().getAbsolutePath(), after.getBinaryFile().getAbsolutePath());
        assertEquals(before.getUploadDate(), after.getUploadDate());
        assertEquals(before.getDownloadCount(), after.getDownloadCount());
    }
}
