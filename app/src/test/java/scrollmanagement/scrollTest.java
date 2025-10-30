package scrollmanagement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ScrollTest {

    private Scroll scroll;
    private File testFile;

    @BeforeEach
    void setUp() {
        testFile = new File("testfile.bin");
        scroll = new Scroll("Ancient Text", "user123", testFile);
    }

    @Test
    void testConstructorInitialization() {
        assertNotNull(scroll.getScrollId());
        assertEquals("Ancient Text", scroll.getScrollName());
        assertEquals("user123", scroll.getUploaderId());
        assertEquals(testFile, scroll.getBinaryFile());
        assertEquals(0, scroll.getDownloadCount());
        assertEquals(1, scroll.getUploadCount());
        assertNotNull(scroll.getUploadDate());
        assertNotNull(scroll.getLastModified());
    }

    @Test
    void testSetScrollNameUpdatesNameAndTimestamp() throws InterruptedException {
        LocalDateTime beforeUpdate = scroll.getLastModified();
        Thread.sleep(10);
        scroll.setScrollName("New Scroll Name");

        assertEquals("New Scroll Name", scroll.getScrollName());
        assertTrue(scroll.getLastModified().isAfter(beforeUpdate));
    }

    @Test
    void testSetBinaryFileUpdatesFileAndTimestamp() throws InterruptedException {
        File newFile = new File("updated.bin");
        LocalDateTime beforeUpdate = scroll.getLastModified();
        Thread.sleep(10);
        scroll.setBinaryFile(newFile);

        assertEquals(newFile, scroll.getBinaryFile());
        assertTrue(scroll.getLastModified().isAfter(beforeUpdate));
    }

    @Test
    void testIncrementDownloadCount() {
        scroll.incrementDownloadCount();
        scroll.incrementDownloadCount();
        assertEquals(2, scroll.getDownloadCount());
    }

    @Test
    void testIncrementUploadCount() {
        scroll.incrementUploadCount();
        scroll.incrementUploadCount();
        assertEquals(3, scroll.getUploadCount()); // started at 1
    }

    @Test
    void testToStringContainsUsefulInformation() {
        String result = scroll.toString();
        assertTrue(result.contains("scrollId="));
        assertTrue(result.contains("scrollName='Ancient Text'"));
        assertTrue(result.contains("uploaderId='user123'"));
        assertTrue(result.contains("downloads=0"));
        assertTrue(result.contains("uploads=1"));
    }
}
